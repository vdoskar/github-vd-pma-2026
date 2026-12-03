package com.example.a11imagetoapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.BundleCompat
import com.example.a11imagetoapp.databinding.ActivityMainBinding

/**
 * Načtení obrázku z galerie (základ podle wiki 011) + vlastní rozšíření:
 * 1. otočení obrázku o 90°,
 * 2. sdílení obrázku do jiné aplikace.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding pro bezpečný přístup k prvkům z activity_main.xml
    private lateinit var binding: ActivityMainBinding

    // Adresa (Uri) aktuálně vybraného obrázku; null = zatím nic nevybráno
    private var selectedUri: Uri? = null

    // Aktuální natočení obrázku ve stupních (0, 90, 180, 270)
    private var rotation = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Propojení XML layoutu s aktivitou
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Registrace "spouštěče", který otevře systémový výběr obsahu a počká na výsledek.
        // ActivityResultContracts.GetContent() vrátí Uri (adresu) vybraného souboru,
        // nebo null, pokud uživatel výběr zruší.
        val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            // Obrázek nastavíme jen tehdy, když uživatel opravdu něco vybral
            // (pokud zmáčkne Zpět, uri je null a původní obrázek v ImageView zůstane)
            uri?.let {
                rotation = 0f // nový obrázek začíná bez natočení
                showImage(it)
            }
        }

        // Po otočení displeje se aktivita vytvoří znovu → obnovíme vybraný obrázek i natočení
        if (savedInstanceState != null) {
            rotation = savedInstanceState.getFloat(STATE_ROTATION)
            BundleCompat.getParcelable(savedInstanceState, STATE_URI, Uri::class.java)?.let { showImage(it) }
        }

        // Reakce na kliknutí na tlačítko "Vybrat obrázek"
        binding.btnTakeImage.setOnClickListener {
            // Spustí systémový výběr souborů s filtrem "image/*" (zobrazí pouze obrázky)
            getContent.launch("image/*")
        }

        // ROZŠÍŘENÍ 1: otočení o 90° – mění se jen zobrazení (vlastnost rotation u View),
        // samotný soubor v galerii zůstává beze změny
        binding.btnRotate.setOnClickListener {
            rotation = (rotation + 90f) % 360f
            binding.ivImage.rotation = rotation
        }

        // ROZŠÍŘENÍ 2: sdílení – implicitní Intent, systém nabídne aplikace, které umí přijmout obrázek
        binding.btnShare.setOnClickListener { shareImage() }
    }

    /** Zobrazí obrázek z [uri] v ImageView a zpřístupní tlačítka Otočit / Sdílet. */
    private fun showImage(uri: Uri) {
        selectedUri = uri
        binding.ivImage.setImageURI(uri)
        binding.ivImage.rotation = rotation
        binding.btnRotate.isEnabled = true
        binding.btnShare.isEnabled = true
    }

    /** Otevře systémový dialog pro sdílení vybraného obrázku. */
    private fun shareImage() {
        val uri = selectedUri ?: return
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            // Cílová aplikace dostane dočasné právo obrázek přečíst
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        // createChooser = vždy zobrazí výběr aplikace (nezapamatuje si "výchozí")
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
    }

    // Uložení stavu před zničením aktivity (např. při otočení displeje)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(STATE_URI, selectedUri)
        outState.putFloat(STATE_ROTATION, rotation)
    }

    private companion object {
        const val STATE_URI = "selected_uri"
        const val STATE_ROTATION = "rotation"
    }
}
