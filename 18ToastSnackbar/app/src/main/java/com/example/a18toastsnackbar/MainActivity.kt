package com.example.a18toastsnackbar

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.a18toastsnackbar.databinding.ActivityMainBinding
import com.example.a18toastsnackbar.databinding.ToastIconBinding
import com.google.android.material.snackbar.Snackbar

/**
 * Ukázka dvou krátkých zpráv pro uživatele.
 * Toast jen něco oznámí a sám zmizí. Snackbar může mít navíc tlačítko, tady zrušení rezervace.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Obyčejný Toast. Bez show() by se jen vytvořil a nic by se neukázalo.
        binding.btnToast.setOnClickListener {
            Toast.makeText(this, R.string.toast_text, Toast.LENGTH_SHORT).show()
        }

        // 2. Toast s vlastní ikonou
        binding.btnToastIcon.setOnClickListener { showIconToast() }

        // 3. Snackbar s tlačítkem
        binding.btnSnackbar.setOnClickListener { reserve() }
    }

    /**
     * Obyčejnému Toastu ikonu změnit nejde, proto dostane vlastní layout toast_icon.xml.
     * Vlastnost view je od Androidu 11 označená jako zastaralá, ale dokud je aplikace otevřená
     * na obrazovce, funguje. Z pozadí by Android takový Toast nezobrazil.
     */
    @Suppress("DEPRECATION")
    private fun showIconToast() {
        val toastBinding = ToastIconBinding.inflate(layoutInflater)
        toastBinding.tvToastText.setText(R.string.toast_icon_text)

        val toast = Toast(this)
        toast.duration = Toast.LENGTH_LONG
        toast.view = toastBinding.root
        toast.show()
    }

    /** Zarezervuje auto a nabídne zrušení. */
    private fun reserve() {
        binding.tvStatus.setText(R.string.status_reserved)

        // První parametr je view, podle kterého Snackbar najde místo dole na obrazovce
        Snackbar.make(binding.root, R.string.snackbar_text, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) {
                binding.tvStatus.setText(R.string.status_free)
            }
            .show()
    }
}
