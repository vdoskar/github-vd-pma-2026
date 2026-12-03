package com.example.a12arandomapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.a12arandomapp.databinding.ActivityMainBinding
import kotlin.random.Random

/**
 * Hra „Uhádni číslo“ (wiki 012): náhodné číslo 1–10, tip uživatele, výsledek v Toastu.
 * Po výhře se vygeneruje nové číslo a vynuluje počítadlo pokusů.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding – umožňuje bezpečně přistupovat k prvkům z activity_main.xml bez findViewById
    private lateinit var binding: ActivityMainBinding

    // Proměnná pro uložení tajného čísla, které uživatel hádá
    private var secretNumber = 0

    // Počítadlo pokusů v aktuálním kole
    private var attempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Propojení XML layoutu s touto aktivitou pomocí ViewBindingu
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hned po spuštění aplikace vygenerujeme první tajné číslo
        newNumber()

        // Reakce na kliknutí na tlačítko "Zkontrolovat tip"
        binding.btnCheck.setOnClickListener {
            // Načteme text z EditTextu a převedeme ho na String
            val guessText = binding.etGuess.text.toString()

            // Bezpečný převod textu na celé číslo (Int).
            // Pokud je pole prázdné nebo neplatné, vrátí null místo toho, aby aplikace spadla.
            val guess = guessText.toIntOrNull()

            // Kontrola, zda uživatel vůbec zadal číslo
            if (guess == null) {
                Toast.makeText(this, R.string.error_not_number, Toast.LENGTH_SHORT).show()
                // Ukončí pouze tento blok kliknutí (ne celou metodu onCreate)
                return@setOnClickListener
            }

            // Kontrola, zda je zadané číslo v povoleném rozsahu 1 až 10
            if (guess !in 1..10) {
                Toast.makeText(this, R.string.error_out_of_range, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Platný tip – přičteme 1 pokus
            attempts++

            // Porovnání tipu s tajným číslem (when je přehlednější náhrada za if / else if / else)
            when {
                guess == secretNumber -> {
                    Toast.makeText(
                        this,
                        getString(R.string.result_correct, attempts),
                        Toast.LENGTH_SHORT
                    ).show()
                    // Po výhře rovnou vygenerujeme nové číslo a vynulujeme pokusy pro další hru
                    newNumber()
                    attempts = 0
                }
                guess < secretNumber -> {
                    Toast.makeText(this, R.string.result_higher, Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Toast.makeText(this, R.string.result_lower, Toast.LENGTH_SHORT).show()
                }
            }

            // Vyčistíme textové pole, aby uživatel nemusel předchozí tip ručně mazat
            binding.etGuess.text.clear()
        }
    }

    // Pomocná funkce pro vygenerování náhodného čísla od 1 do 10
    private fun newNumber() {
        // První parametr (1) je včetně, druhý parametr (11) je bez něj -> tedy 1 až 10
        secretNumber = Random.nextInt(1, 11)
    }
}
