package com.example.a15restapi

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.a15restapi.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.URL

/**
 * Generátor programátorských vtipů – stahuje data z veřejného REST API (základ podle wiki 016a).
 *
 * Postup při každém načtení:
 * 1. ukázat ProgressBar (hlavní vlákno),
 * 2. stáhnout text ze serveru (vlákno na pozadí, Dispatchers.IO),
 * 3. rozebrat JSON pomocí JSONObject,
 * 4. zobrazit výsledek nebo chybu (zpět na hlavním vlákně).
 *
 * Rozšíření ze zadání: sdílení vtipu, historie posledních vtipů a překlad do češtiny.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Aktuální vtip (otázka + pointa na dvou řádcích); null = nic načteno nebo nastala chyba
    private var currentJoke: String? = null

    // Český překlad aktuálního vtipu; null = zatím nepřeloženo
    private var translation: String? = null

    // Předchozí vtipy, nejnovější je první. ArrayList kvůli uložení do Bundle.
    private var history = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLoadJoke.setOnClickListener { loadJoke() }
        binding.btnTranslate.setOnClickListener { translateJoke() }
        binding.btnShare.setOnClickListener { shareJoke() }

        // Po otočení displeje se aktivita vytvoří znovu → obnovíme uložený stav
        if (savedInstanceState != null) {
            currentJoke = savedInstanceState.getString(STATE_JOKE)
            translation = savedInstanceState.getString(STATE_TRANSLATION)
            history = savedInstanceState.getStringArrayList(STATE_HISTORY) ?: ArrayList()
        }
        showHistory()

        // Máme obnovený vtip → jen ho ukážeme. Jinak (první spuštění) stáhneme nový.
        if (currentJoke != null) showJoke() else loadJoke()
    }

    /** Stáhne nový vtip z API a zobrazí ho. */
    private fun loadJoke() {
        // Korutina svázaná s životním cyklem aktivity (při jejím zániku se sama zruší)
        lifecycleScope.launch {
            // 1. Příprava UI před stahováním (běží na hlavním vlákně)
            setLoading(true)

            try {
                // 2. Síťový požadavek na pozadí; korutina tu počká, ale hlavní vlákno je volné
                val responseText = downloadText(JOKE_API_URL)

                // 3. Zpracování JSONu: hodnoty vytáhneme podle názvů klíčů.
                // Když klíč chybí, getString vyhodí JSONException.
                val json = JSONObject(responseText)
                val setup = json.getString("setup")
                val delivery = json.getString("delivery")

                // 4. Předchozí vtip odložíme do historie a zobrazíme nový
                addToHistory(currentJoke)
                currentJoke = "$setup\n$delivery"
                translation = null
                showJoke()

            } catch (e: IOException) {
                // Vypnutý internet, nedostupný server, vypršení limitu, chybový HTTP kód (4xx/5xx)
                showError(getString(R.string.error_connection))
            } catch (e: JSONException) {
                // Server odpověděl, ale v JSONu nejsou data, která čekáme
                showError(getString(R.string.error_bad_response))
            } finally {
                // 5. Provede se vždy – při úspěchu i při chybě
                setLoading(false)
            }
        }
    }

    /**
     * Stáhne odpověď ze zadané adresy (HTTP GET) jako obyčejný text.
     *
     * Android zakazuje síť na hlavním vlákně (NetworkOnMainThreadException), proto Dispatchers.IO.
     * Wiki používá zkratku URL(address).readText(). Ta ale nemá časový limit – kdyby server
     * neodpovídal, ProgressBar by se točil donekonečna. Proto spojení otevíráme sami a limit
     * nastavíme; po jeho vypršení vznikne SocketTimeoutException (druh IOException).
     */
    private suspend fun downloadText(address: String): String = withContext(Dispatchers.IO) {
        val connection = URL(address).openConnection()
        connection.connectTimeout = TIMEOUT_MS // max. čekání na spojení
        connection.readTimeout = TIMEOUT_MS    // max. čekání na data
        // use { } stream po přečtení (i při chybě) automaticky zavře
        connection.getInputStream().bufferedReader().use { it.readText() }
    }

    /** Zobrazí aktuální vtip a případně jeho překlad. */
    private fun showJoke() {
        val joke = currentJoke ?: return
        // Vtip je uložený jako "otázka\npointa" → rozdělíme ho podle prvního konce řádku
        binding.tvSetup.text = joke.substringBefore("\n")
        binding.tvDelivery.text = joke.substringAfter("\n")
        showTranslation()
        updateJokeButtons()
    }

    /** Zobrazí srozumitelnou chybu místo vtipu (v TextView, navíc krátce i jako Toast). */
    private fun showError(message: String) {
        // Vtip, který na displeji končí, neztratíme – přesuneme ho do historie
        addToHistory(currentJoke)
        currentJoke = null
        translation = null
        binding.tvSetup.text = getString(R.string.error_title)
        binding.tvDelivery.text = message
        showTranslation()
        Toast.makeText(this, R.string.error_title, Toast.LENGTH_SHORT).show()
    }

    /** Během stahování ukáže ProgressBar a vypne tlačítka (zabrání dvojímu požadavku). */
    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLoadJoke.isEnabled = !loading
        if (loading) {
            binding.btnTranslate.isEnabled = false
            binding.btnShare.isEnabled = false
        } else {
            updateJokeButtons()
        }
    }

    /** Sdílet a Přeložit mají smysl jen s načteným vtipem (a překládat stačí jednou). */
    private fun updateJokeButtons() {
        binding.btnShare.isEnabled = currentJoke != null
        binding.btnTranslate.isEnabled = currentJoke != null && translation == null
    }

    // ------------------------------------------------------------------
    // ROZŠÍŘENÍ 1: SDÍLENÍ (implicitní Intent, stejně jako v 14IntentsDialog)
    // ------------------------------------------------------------------
    private fun shareJoke() {
        val joke = currentJoke ?: return
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            // Pokud je vtip přeložený, pošleme překlad, jinak anglický originál
            putExtra(Intent.EXTRA_TEXT, translation ?: joke)
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)))
    }

    // ------------------------------------------------------------------
    // ROZŠÍŘENÍ 2: HISTORIE posledních vtipů v TextView
    // ------------------------------------------------------------------

    /** Přidá [joke] na začátek historie a nechá jen posledních [MAX_HISTORY] vtipů. */
    private fun addToHistory(joke: String?) {
        if (joke == null) return // při prvním načtení ještě žádný předchozí vtip není
        history.add(0, joke)
        if (history.size > MAX_HISTORY) history.removeAt(history.size - 1)
        showHistory()
    }

    private fun showHistory() {
        if (history.isEmpty()) return // v layoutu je text "Zatím žádné předchozí vtipy."
        // joinToString spojí vtipy do jednoho textu, mezi nimi bude prázdný řádek
        binding.tvHistory.text = history.joinToString("\n\n") { "• $it" }
    }

    // ------------------------------------------------------------------
    // ROZŠÍŘENÍ 3: PŘEKLAD DO ČEŠTINY (druhé REST API – MyMemory, bez registrace)
    // ------------------------------------------------------------------
    private fun translateJoke() {
        val joke = currentJoke ?: return
        lifecycleScope.launch {
            setLoading(true)
            try {
                // Text vkládáme do adresy → Uri.encode převede mezery, "?", "&", "#" apod.
                // na bezpečný tvar (např. mezera → %20), jinak by se adresa rozbila
                val url = TRANSLATE_API_URL + Uri.encode(joke)
                val json = JSONObject(downloadText(url))

                // Chybu (např. vyčerpaný denní limit) hlásí API číslem v poli responseStatus
                if (json.getInt("responseStatus") != 200) throw JSONException("Chyba překladače")

                // Vnořený JSON: { "responseData": { "translatedText": "..." } }
                translation = json.getJSONObject("responseData").getString("translatedText")
                showTranslation()

            } catch (e: IOException) {
                showTranslationError()
            } catch (e: JSONException) {
                showTranslationError()
            } finally {
                setLoading(false)
            }
        }
    }

    /** Ukáže překlad pod vtipem; pokud žádný není, TextView úplně skryje. */
    private fun showTranslation() {
        binding.tvTranslation.text = translation
        binding.tvTranslation.visibility = if (translation != null) View.VISIBLE else View.GONE
    }

    // Při chybě překladu originál na displeji zůstává, proto stačí Toast
    private fun showTranslationError() {
        Toast.makeText(this, R.string.error_translation, Toast.LENGTH_LONG).show()
    }

    // Uložení stavu před zničením aktivity (např. při otočení displeje)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_JOKE, currentJoke)
        outState.putString(STATE_TRANSLATION, translation)
        outState.putStringArrayList(STATE_HISTORY, history)
    }

    private companion object {
        // Veřejné API pro programátorské vtipy: safe-mode filtruje nevhodný obsah,
        // type=twopart vrací jen vtipy s otázkou (setup) a pointou (delivery)
        const val JOKE_API_URL =
            "https://v2.jokeapi.dev/joke/Programming?safe-mode&type=twopart"

        // langpair=en|cs = z angličtiny do češtiny (%7C je zakódovaný znak "|"), text se přidá za q=
        const val TRANSLATE_API_URL =
            "https://api.mymemory.translated.net/get?langpair=en%7Ccs&q="

        const val TIMEOUT_MS = 10_000 // 10 sekund
        const val MAX_HISTORY = 5

        const val STATE_JOKE = "joke"
        const val STATE_TRANSLATION = "translation"
        const val STATE_HISTORY = "history"
    }
}
