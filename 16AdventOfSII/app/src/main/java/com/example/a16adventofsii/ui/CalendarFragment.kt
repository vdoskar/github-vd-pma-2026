package com.example.a16adventofsii.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a16adventofsii.ChallengeActivity
import com.example.a16adventofsii.R
import com.example.a16adventofsii.data.AdventDatabaseInstance
import com.example.a16adventofsii.data.Challenges
import com.example.a16adventofsii.data.Progress
import com.example.a16adventofsii.databinding.FragmentCalendarBinding
import com.google.android.material.snackbar.Snackbar
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Nastavení testovacího dne v DataStore (jako v 08bDataStore), aby vydrželo i po zavření aplikace.
// Den se ukládá jako text a při čtení se převede na číslo.
val Context.dataStore by preferencesDataStore(name = "advent_settings")
val TEST_MODE_KEY = booleanPreferencesKey("TEST_MODE")
val TEST_DAY_KEY = stringPreferencesKey("TEST_DAY")

/** Hlavní obrazovka: seznam 24 dnů a testovací přepínač dne. */
class CalendarFragment : Fragment() {

    // View fragmentu může zaniknout dřív než fragment, proto se binding v onDestroyView uvolní
    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    // Kolik dnů je právě odemčených. Změna hodnoty překreslí seznam (jako searchQuery v 09NoteApp).
    private val unlockedDays = MutableStateFlow(0)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = DayAdapter(onDayClick = { openDay(it) })
        binding.recyclerViewDays.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewDays.adapter = adapter

        loadTestDay()

        val progressDao = AdventDatabaseInstance.getDatabase(requireContext()).progressDao()
        viewLifecycleOwner.lifecycleScope.launch {
            // Data se sbírají jen když je obrazovka vidět
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Při změně počtu odemčených dnů collectLatest zruší předchozí sběr a začne nový.
                // Vnitřní collect reaguje na každou změnu postupu v databázi.
                unlockedDays.collectLatest { unlocked ->
                    progressDao.getAllProgress().collect { progressList ->
                        adapter.submitList(createItems(unlocked, progressList))
                        val solvedCount = progressList.filter { it.solved }.size
                        binding.tvProgress.text =
                            getString(R.string.progress_text, solvedCount, Challenges.all.size, unlocked)
                    }
                }
            }
        }
    }

    /** Spojí seznam výzev s postupem z databáze. Odemčené jsou dny 1 až [unlocked]. */
    private fun createItems(unlocked: Int, progressList: List<Progress>): List<DayItem> {
        val solvedDays = progressList.filter { it.solved }.map { it.day }
        val hintDays = progressList.filter { it.hintUsed }.map { it.day }
        return Challenges.all.map { challenge ->
            DayItem(
                challenge = challenge,
                locked = challenge.day > unlocked,
                solved = challenge.day in solvedDays,
                hintUsed = challenge.day in hintDays
            )
        }
    }

    /** Načte uložený testovací den a potom zapne ovládací prvky. */
    private fun loadTestDay() {
        viewLifecycleOwner.lifecycleScope.launch {
            val preferences = requireContext().dataStore.data.first()
            binding.switchTestMode.isChecked = preferences[TEST_MODE_KEY] ?: false
            binding.sbDay.progress = preferences[TEST_DAY_KEY]?.toIntOrNull() ?: DEFAULT_TEST_DAY
            updateUnlockedDays()

            // Listenery nastavíme až teď, aby se načtené hodnoty zbytečně znovu neukládaly
            binding.switchTestMode.setOnCheckedChangeListener { _, _ ->
                updateUnlockedDays()
                saveTestDay()
            }
            binding.sbDay.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                // Volá se průběžně, takže se dny zamykají a odemykají už při tažení
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    updateUnlockedDays()
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                // Uložit stačí až po puštění posuvníku
                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    saveTestDay()
                }
            })
        }
    }

    private fun saveTestDay() {
        val testMode = binding.switchTestMode.isChecked
        val testDay = binding.sbDay.progress
        viewLifecycleOwner.lifecycleScope.launch {
            requireContext().dataStore.edit { preferences ->
                preferences[TEST_MODE_KEY] = testMode
                preferences[TEST_DAY_KEY] = testDay.toString()
            }
        }
    }

    /** Zjistí, kolik dnů je odemčených: podle posuvníku, nebo podle skutečného data. */
    private fun updateUnlockedDays() {
        if (binding.switchTestMode.isChecked) {
            val testDay = binding.sbDay.progress
            binding.sbDay.visibility = View.VISIBLE
            binding.tvDate.text =
                if (testDay == 0) getString(R.string.date_test_before) else getString(R.string.date_test, testDay)
            unlockedDays.value = testDay
        } else {
            binding.sbDay.visibility = View.GONE
            val now = System.currentTimeMillis()
            binding.tvDate.text =
                getString(R.string.date_today, DateFormat.getDateTimeInstance().format(Date(now)))
            unlockedDays.value = getUnlockedDays(now)
        }
    }

    /** Převede čas v milisekundách na počet odemčených dnů (0 až 24). */
    private fun getUnlockedDays(now: Long): Int {
        if (now < ADVENT_START) return 0
        // Kolik celých dnů uběhlo od 1. prosince, plus první den
        val day = (now - ADVENT_START) / DAY_MILLIS + 1
        return if (day > Challenges.all.size) Challenges.all.size else day.toInt()
    }

    /** Zamčený den jen oznámí, kdy se otevře. Odemčený otevře výzvu a předá jí číslo dne. */
    private fun openDay(item: DayItem) {
        if (item.locked) {
            val message = getString(R.string.day_locked, item.challenge.day)
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(requireContext(), ChallengeActivity::class.java)
            .putExtra(ChallengeActivity.EXTRA_DAY, item.challenge.day)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        // 1. prosince 2026 0:00 českého času v milisekundách (stejná jednotka jako currentTimeMillis)
        const val ADVENT_START = 1796079600000L
        const val DAY_MILLIS = 24 * 60 * 60 * 1000L
        const val DEFAULT_TEST_DAY = 5
    }
}
