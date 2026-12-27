package com.example.a17lbctipovacka.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Duel
import com.example.a17lbctipovacka.data.Round
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.FragmentListBinding
import com.google.firebase.firestore.ListenerRegistration

/** Rozpis a výsledky duelů po kolech. */
class DuelsFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!
    private val adapter = RowAdapter(onRowClick = {})

    private var users = emptyList<User>()
    private var duels = emptyList<Duel>()
    private var rounds = emptyList<Round>()
    private var numbers = emptyList<Int>() // čísla rozlosovaných kol
    private var selectedNumber = 0         // 0 = ještě nic nevybráno
    private var selectedByUser = false
    private val listeners = mutableListOf<ListenerRegistration>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.tvEmpty.setText(R.string.no_duels)
        binding.spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Spinner hlásí i výběr, který nastavil kód
                if (numbers[position] != selectedNumber) selectedByUser = true
                selectedNumber = numbers[position]
                showDuels()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    override fun onStart() {
        super.onStart()
        listeners.add(Db.users.addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            users = snapshot.documents.map { User.from(it) }
            showDuels()
        })
        listeners.add(Db.rounds.addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            val firstLoad = rounds.isEmpty()
            rounds = snapshot.documents.map { Round.from(it) }
            // Duely mohly přijít dřív než kola, pak je potřeba výběr opravit
            if (firstLoad && !selectedByUser) selectedNumber = 0
            showNumbers()
            showDuels()
        })
        listeners.add(Db.duels.addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            duels = snapshot.documents.map { Duel.from(it) }
            showNumbers()
            showDuels()
        })
    }

    override fun onStop() {
        for (listener in listeners) listener.remove()
        listeners.clear()
        super.onStop()
    }

    /** Naplní výběr kol. Poprvé se vybere kolo s nejbližší uzávěrkou. */
    private fun showNumbers() {
        numbers = duels.map { it.roundNumber }.distinct().sorted()
        binding.tvEmpty.visibility = if (numbers.isEmpty()) View.VISIBLE else View.GONE
        binding.spinner.visibility = if (numbers.isEmpty()) View.GONE else View.VISIBLE
        if (numbers.isEmpty()) return

        if (selectedNumber !in numbers) {
            val current = Round.current(rounds)?.number
            selectedNumber = if (current != null && current in numbers) current else numbers.first()
        }
        val labels = numbers.map { getString(R.string.round_title, it) }
        Ui.fillSpinner(binding.spinner, labels, numbers.indexOf(selectedNumber))
    }

    private fun showDuels() {
        adapter.submitList(duels.filter { it.roundNumber == selectedNumber }.map { duel ->
            val title =
                if (duel.playerB == "") getString(R.string.duel_free, nick(duel.playerA))
                else getString(R.string.duel_title, nick(duel.playerA), nick(duel.playerB))
            val value = when {
                !duel.evaluated -> ""
                duel.playerB == "" -> duel.pointsA.toString()
                else -> getString(R.string.duel_score, duel.pointsA, duel.pointsB)
            }
            Row(id = duel.id, title = title, value = value, mine = duel.hasPlayer(Db.myId))
        })
    }

    private fun nick(userId: String): String =
        users.find { it.id == userId }?.nick ?: getString(R.string.deleted_player)

    private fun logError(error: Exception?) {
        Log.w("DuelsFragment", "Data se nepodařilo načíst", error)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
