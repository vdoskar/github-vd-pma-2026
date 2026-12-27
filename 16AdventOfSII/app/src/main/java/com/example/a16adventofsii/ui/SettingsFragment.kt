package com.example.a16adventofsii.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.a16adventofsii.R
import com.example.a16adventofsii.data.AdventDatabaseInstance
import com.example.a16adventofsii.databinding.FragmentSettingsBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Nastavení: informace o aplikaci a smazání postupu. */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnReset.setOnClickListener { confirmReset() }
    }

    /** Smazání nejde vrátit, proto se nejdřív zeptáme. */
    private fun confirmReset() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.reset_dialog_title)
            .setMessage(R.string.reset_dialog_message)
            .setPositiveButton(R.string.reset_dialog_yes) { _, _ -> resetProgress() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun resetProgress() {
        val progressDao = AdventDatabaseInstance.getDatabase(requireContext()).progressDao()
        viewLifecycleOwner.lifecycleScope.launch {
            // Načteme aktuální seznam a smažeme záznamy jeden po druhém
            for (progress in progressDao.getAllProgress().first()) {
                progressDao.delete(progress)
            }
            Snackbar.make(binding.root, R.string.reset_done, Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
