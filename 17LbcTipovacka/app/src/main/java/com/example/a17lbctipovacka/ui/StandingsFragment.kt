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
import com.example.a17lbctipovacka.data.Result
import com.example.a17lbctipovacka.data.Round
import com.example.a17lbctipovacka.data.Standings
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.FragmentListBinding
import com.google.firebase.firestore.ListenerRegistration

/** Žebříček celé sezóny (body z duelů) nebo jednoho kola (body z tipů). */
class StandingsFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!
    private val adapter = RowAdapter(onRowClick = {})

    private var users = emptyList<User>()
    private var duels = emptyList<Duel>()
    private var rounds = emptyList<Round>()   // jen vyhodnocená kola
    private var results = emptyList<Result>() // body vybraného kola
    private var selectedId = ""               // prázdné = celá sezóna
    private val listeners = mutableListOf<ListenerRegistration>()
    private var resultsListener: ListenerRegistration? = null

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
        binding.tvEmpty.visibility = View.GONE
        binding.spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedId = if (position == 0) "" else rounds[position - 1].id
                listenForResults()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    override fun onStart() {
        super.onStart()
        listeners.add(Db.users.addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            users = snapshot.documents.map { User.from(it) }
            showStandings()
        })
        listeners.add(Db.duels.whereEqualTo("evaluated", true).addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            duels = snapshot.documents.map { Duel.from(it) }
            showStandings()
        })
        listeners.add(Db.rounds.orderBy("number").addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            rounds = snapshot.documents.map { Round.from(it) }.filter { it.evaluated }
            val labels = listOf(getString(R.string.whole_season)) +
                rounds.map { getString(R.string.round_title, it.number) }
            // Když vybrané kolo není v seznamu, indexOfFirst dá -1 a vybere se celá sezóna
            Ui.fillSpinner(binding.spinner, labels, rounds.indexOfFirst { it.id == selectedId } + 1)
        })
    }

    override fun onStop() {
        for (listener in listeners) listener.remove()
        listeners.clear()
        resultsListener?.remove()
        super.onStop()
    }

    /** Body z tipů se stahují jen pro vybrané kolo, aby se zbytečně nečetla celá sezóna. */
    private fun listenForResults() {
        resultsListener?.remove()
        results = emptyList()
        showStandings()
        if (selectedId == "") return
        resultsListener = Db.results.whereEqualTo("roundId", selectedId).addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            results = snapshot.documents.map { Result.from(it) }
            showStandings()
        }
    }

    private fun showStandings() {
        val rows = if (selectedId == "") seasonRows() else roundRows()
        // Po změně pořadí by seznam mohl zůstat odscrollovaný, proto se vrátí na první místo
        adapter.submitList(rows) { _binding?.recyclerView?.scrollToPosition(0) }
    }

    private fun seasonRows(): List<Row> =
        Standings.season(users, duels).mapIndexed { index, row ->
            Row(
                id = row.userId,
                title = getString(R.string.standings_title, index + 1, nick(row.userId)),
                subtitle = getString(R.string.standings_detail, row.wins, row.draws, row.losses, row.tipPoints),
                value = row.points.toString(),
                mine = row.userId == Db.myId
            )
        }

    private fun roundRows(): List<Row> =
        results.sortedByDescending { it.total }.mapIndexed { index, result ->
            val detail = when {
                result.bench -> getString(R.string.standings_bench)
                result.powerPlay -> getString(R.string.tip_power_play)
                else -> ""
            }
            Row(
                id = result.userId,
                title = getString(R.string.standings_title, index + 1, nick(result.userId)),
                subtitle = detail,
                value = result.total.toString(),
                mine = result.userId == Db.myId
            )
        }

    private fun nick(userId: String): String =
        users.find { it.id == userId }?.nick ?: getString(R.string.deleted_player)

    private fun logError(error: Exception?) {
        Log.w("StandingsFragment", "Data se nepodařilo načíst", error)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
