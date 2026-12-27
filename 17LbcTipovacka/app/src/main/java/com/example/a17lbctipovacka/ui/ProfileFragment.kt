package com.example.a17lbctipovacka.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.a17lbctipovacka.LoginActivity
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.admin.AdminActivity
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Scoring
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.FragmentProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Nastavení jen pro tento telefon, proto je v DataStore a ne ve Firestore (jako v 08bDataStore)
val Context.dataStore by preferencesDataStore(name = "settings")
val NOTIFICATIONS_KEY = booleanPreferencesKey("NOTIFICATIONS")

/** Profil: zbývající speciální tipy, pravidla, notifikace, odhlášení a vstup do správy. */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val listeners = mutableListOf<ListenerRegistration>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRules.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.rules_title)
                .setMessage(R.string.rules_text)
                .setPositiveButton(R.string.ok, null)
                .show()
        }
        binding.btnAdmin.setOnClickListener {
            startActivity(Intent(requireContext(), AdminActivity::class.java))
        }
        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val preferences = requireContext().dataStore.data.first()
            binding.switchNotifications.isChecked = preferences[NOTIFICATIONS_KEY] ?: true
            // Listener až po načtení, aby se hodnota zbytečně znovu neukládala
            binding.switchNotifications.setOnCheckedChangeListener { _, checked -> saveNotifications(checked) }
        }
    }

    private fun saveNotifications(enabled: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            requireContext().dataStore.edit { it[NOTIFICATIONS_KEY] = enabled }
        }
    }

    override fun onStart() {
        super.onStart()
        listeners.add(Db.users.document(Db.myId).addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            val user = User.from(snapshot)
            binding.tvNick.text = user.nick
            binding.tvPowerPlays.text = getString(
                R.string.power_plays_used, user.powerPlayRounds.size, Scoring.MAX_POWER_PLAYS
            )
            // Tlačítko jen skrýváme, skutečnou ochranu dělají pravidla na serveru
            binding.btnAdmin.visibility = if (user.isAdmin) View.VISIBLE else View.GONE
        })
        listeners.add(
            Db.results.whereEqualTo("userId", Db.myId).whereEqualTo("bench", true)
                .addSnapshotListener { snapshot, error ->
                    if (snapshot == null) return@addSnapshotListener logError(error)
                    binding.tvBenches.text = getString(
                        R.string.benches_used, snapshot.documents.size, Scoring.MAX_BENCHES
                    )
                }
        )
    }

    override fun onStop() {
        for (listener in listeners) listener.remove()
        listeners.clear()
        super.onStop()
    }

    private fun logError(error: Exception?) {
        Log.w("ProfileFragment", "Data se nepodařilo načíst", error)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
