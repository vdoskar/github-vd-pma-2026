package com.example.a12bmustangroulette

import android.os.Bundle
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.a12bmustangroulette.databinding.ActivityMainBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Vlastní aplikace s prvkem náhodnosti (úkol 012, druhá část): „Mustang ruleta“.
 * Po stisku tlačítka se ruleta chvíli protáčí (jako kostka v 01hodkostkou)
 * a pak náhodně vylosuje model Mustangu, barvu a čas kola na okruhu.
 */
class MainActivity : AppCompatActivity() {

    /**
     * Jeden model Mustangu.
     * [minLapSeconds]..[maxLapSeconds] = rozsah, ze kterého se losuje čas kola –
     * silnější model má rychlejší (kratší) časy.
     */
    private data class Mustang(
        @StringRes val nameRes: Int,
        @DrawableRes val imageRes: Int,
        val minLapSeconds: Int,
        val maxLapSeconds: Int
    )

    // Seznam modelů, ze kterých se losuje (ukázkové časy kola)
    private val mustangs = listOf(
        Mustang(R.string.mustang_ecoboost, R.drawable.mustang_ecoboost, 95, 110),
        Mustang(R.string.mustang_v8, R.drawable.mustang_v8, 85, 98),
        Mustang(R.string.mustang_shelby, R.drawable.mustang_shelby, 78, 90)
    )

    private lateinit var binding: ActivityMainBinding

    // Poslední výsledek (indexy do seznamů + čas). -1 = zatím nic nevylosováno.
    private var mustangIndex = -1
    private var colorIndex = -1
    private var lapSeconds = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Po otočení displeje obnovíme poslední výsledek
        if (savedInstanceState != null) {
            mustangIndex = savedInstanceState.getInt(STATE_MUSTANG, -1)
            colorIndex = savedInstanceState.getInt(STATE_COLOR, -1)
            lapSeconds = savedInstanceState.getInt(STATE_LAP, 0)
            if (mustangIndex >= 0) showResult()
        }

        binding.btnSpin.setOnClickListener { spin() }
    }

    /** Spustí „protáčení“ rulety a na konci vylosuje výsledek. */
    private fun spin() {
        // Korutina svázaná s životním cyklem aktivity – při zavření aktivity se sama zruší
        lifecycleScope.launch {
            binding.btnSpin.isEnabled = false // zabrání opakovanému spuštění během animace

            // Animace: 10× ukážeme náhodný obrázek, delay() NEblokuje hlavní vlákno
            repeat(10) {
                binding.ivMustang.setImageResource(mustangs.random().imageRes)
                delay(120)
            }

            // Skutečné losování výsledku
            val colors = resources.getStringArray(R.array.mustang_colors)
            mustangIndex = Random.nextInt(mustangs.size)          // 0 .. size-1
            colorIndex = Random.nextInt(colors.size)
            val mustang = mustangs[mustangIndex]
            // horní mez nextInt je bez ní → +1, aby šlo vylosovat i maxLapSeconds
            lapSeconds = Random.nextInt(mustang.minLapSeconds, mustang.maxLapSeconds + 1)

            showResult()
            binding.btnSpin.isEnabled = true
        }
    }

    /** Zobrazí uložený výsledek (obrázek + text). */
    private fun showResult() {
        val mustang = mustangs[mustangIndex]
        val color = resources.getStringArray(R.array.mustang_colors)[colorIndex]
        val modelName = getString(mustang.nameRes)

        binding.ivMustang.setImageResource(mustang.imageRes)
        binding.ivMustang.contentDescription = modelName
        // Čas kola v sekundách převedeme na minuty a sekundy (např. 95 s → 1:35)
        binding.tvResult.text = getString(
            R.string.result_text, modelName, color, lapSeconds / 60, lapSeconds % 60
        )
    }

    // Uložení výsledku před zničením aktivity (např. při otočení displeje)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_MUSTANG, mustangIndex)
        outState.putInt(STATE_COLOR, colorIndex)
        outState.putInt(STATE_LAP, lapSeconds)
    }

    private companion object {
        const val STATE_MUSTANG = "mustang_index"
        const val STATE_COLOR = "color_index"
        const val STATE_LAP = "lap_seconds"
    }
}
