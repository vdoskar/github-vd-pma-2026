package com.example.a14intentsdialog

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.a14intentsdialog.databinding.ActivityMainBinding

/**
 * „Rychlé akce“ – implicitní Intenty v kombinaci s AlertDialogy (základ podle wiki 015).
 *
 * Implicitní Intent = neříkáme, KTEROU aktivitu otevřít, ale jen CO chceme udělat
 * (zobrazit web, vytočit číslo, sdílet text). Vhodnou aplikaci najde sám Android.
 *
 * Tři typy dialogů:
 * 1. potvrzovací (Ano / Zrušit)  → otevření webu,
 * 2. výběrový (seznam položek)   → vytočení čísla,
 * 3. informační (jen OK)         → upozornění na prázdnou zprávu při sdílení.
 *
 * Rozšíření ze zadání: otevření mapy a odeslání e-mailu.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding pro bezpečný přístup k prvkům z activity_main.xml
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ------------------------------------------------------------------
        // 1. POTVRZOVACÍ ALERTDIALOG + OTEVŘENÍ WEBU (Intent.ACTION_VIEW)
        // ------------------------------------------------------------------
        binding.btnOpenWeb.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.web_dialog_title)
                .setMessage(R.string.web_dialog_message)
                // Lambda dostává 2 parametry (dialog, které tlačítko) – nepotřebujeme je, proto _, _
                .setPositiveButton(R.string.yes) { _, _ ->
                    // Systému předáme jen akci a adresu. Podle "https" pozná, že má otevřít prohlížeč.
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(MUSTANG_WEB_URL))
                    startIntent(intent)
                }
                // Pokud jako listener předáme null, dialog se po kliknutí jen zavře
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        // ------------------------------------------------------------------
        // 2. VÝBĚROVÝ ALERTDIALOG + ČÍSELNÍK (Intent.ACTION_DIAL)
        // ------------------------------------------------------------------
        binding.btnDial.setOnClickListener {
            // Popisky pro uživatele a odpovídající čísla – dvě pole se stejným pořadím
            val contacts = resources.getStringArray(R.array.contact_names)
            val numbers = resources.getStringArray(R.array.contact_numbers)

            AlertDialog.Builder(this)
                .setTitle(R.string.dial_dialog_title)
                // POZOR: setItems se nesmí kombinovat se setMessage – seznam by se nezobrazil
                .setItems(contacts) { _, which ->
                    // 'which' = index položky, na kterou uživatel klikl (0, 1 nebo 2)
                    val selectedNumber = numbers[which]

                    // ACTION_DIAL jen otevře číselník s předvyplněným číslem, hovor sám nespustí.
                    // Proto nepotřebuje oprávnění v manifestu (ACTION_CALL by potřeboval CALL_PHONE).
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$selectedNumber"))
                    startIntent(intent)
                }
                .setNegativeButton(R.string.close, null)
                .show()
        }

        // ------------------------------------------------------------------
        // 3. INFORMAČNÍ ALERTDIALOG + SDÍLENÍ TEXTU (Intent.ACTION_SEND)
        // ------------------------------------------------------------------
        binding.btnShare.setOnClickListener {
            // trim() odstraní mezery na začátku a konci → samotné mezery se berou jako prázdný text
            val message = binding.etMessage.text.toString().trim()

            // Prázdné pole → upozorníme uživatele a dál nepokračujeme
            if (message.isEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.empty_dialog_title)
                    .setMessage(R.string.empty_dialog_message)
                    .setPositiveButton(R.string.ok, null)
                    .show()
                // Ukončí jen tento listener (ne celou metodu onCreate)
                return@setOnClickListener
            }

            // type = druh dat (MIME typ); podle něj systém nabídne aplikace, které umí přijmout text
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }

            // createChooser zajistí, že se uživateli vždy zobrazí výběr aplikací
            startIntent(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)))
        }

        // ------------------------------------------------------------------
        // ROZŠÍŘENÍ 1: MAPA (Intent.ACTION_VIEW + geo:)
        // ------------------------------------------------------------------
        binding.btnOpenMap.setOnClickListener {
            // Stejná akce jako u webu, ale adresa začíná "geo:" → otevřou se mapy.
            // "0,0" = souřadnice neurčujeme, místo se vyhledá podle textu za q=
            // Uri.encode převede mezery a diakritiku do tvaru povoleného v adrese (mezera → %20)
            val query = Uri.encode(getString(R.string.map_query))
            startIntent(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")))
        }

        // ------------------------------------------------------------------
        // ROZŠÍŘENÍ 2: E-MAIL (Intent.ACTION_SENDTO + mailto:)
        // ------------------------------------------------------------------
        binding.btnSendEmail.setOnClickListener {
            // Díky "mailto:" se nabídnou jen e-mailové aplikace (ACTION_SEND by nabídl i chat apod.)
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$RENTAL_EMAIL")
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject))
            }
            startIntent(emailIntent)
        }
    }

    /**
     * Spustí implicitní [intent]. Na rozdíl od explicitního Intentu není jisté, že v telefonu
     * existuje aplikace, která ho zpracuje. Bez try/catch by v tom případě naše aplikace spadla.
     */
    private fun startIntent(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()
        }
    }

    // Technické hodnoty, které se nepřekládají ani nezobrazují jako text aplikace
    private companion object {
        const val MUSTANG_WEB_URL = "https://www.ford.com/cars/mustang/"
        const val RENTAL_EMAIL = "pujcovna@example.com" // example.com = doména určená pro ukázky
    }
}
