package com.example.a16adventofsii.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.a16adventofsii.R
import com.example.a16adventofsii.data.AdventDatabaseInstance
import com.example.a16adventofsii.data.Challenges
import com.example.a16adventofsii.data.Progress
import com.example.a16adventofsii.databinding.FragmentStatsBinding
import kotlinx.coroutines.launch

/** Přehled: počet hvězd, postup podle předmětů a sdílení výsledku. */
class StatsFragment : Fragment() {

    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!

    // Předměty v pořadí, v jakém se vypíšou
    private val subjects = listOf(
        R.string.subject_pma, R.string.subject_mva, R.string.subject_pr, R.string.subject_cad,
        R.string.subject_im, R.string.subject_mi, R.string.subject_aj, R.string.subject_uxi,
        R.string.subject_pt, R.string.subject_sm, R.string.subject_all
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val progressDao = AdventDatabaseInstance.getDatabase(requireContext()).progressDao()
        viewLifecycleOwner.lifecycleScope.launch {
            progressDao.getAllProgress().collect { showStats(it) }
        }
    }

    private fun showStats(progressList: List<Progress>) {
        val solved = progressList.filter { it.solved }
        val silver = solved.filter { it.hintUsed }.size
        val gold = solved.size - silver
        val solvedDays = solved.map { it.day }

        binding.tvTotal.text = getString(R.string.stats_total, solved.size, Challenges.all.size)
        binding.tvStars.text = getString(R.string.stats_stars, gold, silver)

        // Pro každý předmět jeden řádek, například "Projektové řízení: 1 z 3"
        binding.tvSubjects.text = subjects.joinToString("\n") { subject ->
            val challenges = Challenges.all.filter { it.subjectRes == subject }
            val done = challenges.filter { it.day in solvedDays }
            getString(R.string.stats_subject, getString(subject), done.size, challenges.size)
        }

        binding.btnShare.setOnClickListener { shareResult(solved.size, gold) }
    }

    /** Sdílení textu implicitním Intentem (jako v 14IntentsDialog). */
    private fun shareResult(total: Int, gold: Int) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, total, Challenges.all.size, gold))
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
