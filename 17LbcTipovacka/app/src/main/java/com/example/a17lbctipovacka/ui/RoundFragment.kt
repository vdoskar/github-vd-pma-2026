package com.example.a17lbctipovacka.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.fragment.app.Fragment
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.TipActivity
import com.example.a17lbctipovacka.TipsActivity
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Duel
import com.example.a17lbctipovacka.data.Match
import com.example.a17lbctipovacka.data.Result
import com.example.a17lbctipovacka.data.Round
import com.example.a17lbctipovacka.data.Skater
import com.example.a17lbctipovacka.data.Tip
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.FragmentRoundBinding
import com.google.firebase.firestore.ListenerRegistration

/** Hlavní obrazovka: zápasy vybraného kola, můj soupeř, můj tip a moje body. */
class RoundFragment : Fragment() {

    private var _binding: FragmentRoundBinding? = null
    private val binding get() = _binding!!

    private var rounds = emptyList<Round>()
    private var users = emptyList<User>()
    private var skaters = emptyList<Skater>()
    private var selectedId = "" // ID zobrazeného kola

    // Data vybraného kola, null = ještě nejsou nebo neexistují
    private var duel: Duel? = null
    private var tip: Tip? = null
    private var result: Result? = null

    // Listenery pro celou obrazovku a zvlášť pro vybrané kolo (ty se mění s výběrem)
    private val listeners = mutableListOf<ListenerRegistration>()
    private val roundListeners = mutableListOf<ListenerRegistration>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRoundBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.spinnerRound.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Spinner hlásí i výběr, který nastavil kód, proto se testuje změna
                if (rounds[position].id != selectedId) selectRound(rounds[position].id)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        binding.btnTip.setOnClickListener {
            startActivity(Intent(requireContext(), TipActivity::class.java).putExtra(TipActivity.EXTRA_ROUND, selectedId))
        }
        binding.btnTips.setOnClickListener {
            startActivity(Intent(requireContext(), TipsActivity::class.java).putExtra(TipsActivity.EXTRA_ROUND, selectedId))
        }
    }

    // Data se poslouchají jen když je obrazovka vidět (jako v 10FirestoreTest)
    override fun onStart() {
        super.onStart()
        listeners.add(Db.users.addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            users = snapshot.documents.map { User.from(it) }
            showRound()
        })
        listeners.add(Db.skaters.addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            skaters = snapshot.documents.map { Skater.from(it) }
            showRound()
        })
        listeners.add(Db.rounds.orderBy("number").addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            rounds = snapshot.documents.map { Round.from(it) }
            showRounds()
        })
    }

    override fun onStop() {
        for (listener in listeners + roundListeners) listener.remove()
        listeners.clear()
        roundListeners.clear()
        super.onStop()
    }

    /** Naplní výběr kol. Poprvé se otevře kolo s nejbližší uzávěrkou. */
    private fun showRounds() {
        binding.tvEmpty.visibility = if (rounds.isEmpty()) View.VISIBLE else View.GONE
        binding.layoutRound.visibility = if (rounds.isEmpty()) View.GONE else View.VISIBLE
        if (rounds.isEmpty()) return

        val selected = rounds.find { it.id == selectedId }
            ?: Round.current(rounds)
            ?: return
        val labels = rounds.map { getString(R.string.round_title, it.number) }
        Ui.fillSpinner(binding.spinnerRound, labels, rounds.indexOf(selected))
        selectRound(selected.id)
    }

    /** Začne poslouchat data vybraného kola: duel, můj tip a moje body. */
    private fun selectRound(id: String) {
        val round = rounds.find { it.id == id } ?: return
        selectedId = id
        duel = null
        tip = null
        result = null
        for (listener in roundListeners) listener.remove()
        roundListeners.clear()

        roundListeners.add(
            Db.duels.whereEqualTo("roundNumber", round.number).addSnapshotListener { snapshot, error ->
                if (snapshot == null) return@addSnapshotListener logError(error)
                duel = snapshot.documents.map { Duel.from(it) }.find { it.hasPlayer(Db.myId) }
                showRound()
            }
        )
        roundListeners.add(Db.tips(id).document(Db.myId).addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            tip = if (snapshot.exists()) Tip.from(snapshot) else null
            showRound()
        })
        roundListeners.add(Db.result(id, Db.myId).addSnapshotListener { snapshot, error ->
            if (snapshot == null) return@addSnapshotListener logError(error)
            result = if (snapshot.exists()) Result.from(snapshot) else null
            showRound()
        })
        showRound()
    }

    /** Vykreslí obrazovku z toho, co už je načtené. Volá se po každé změně dat. */
    private fun showRound() {
        val round = rounds.find { it.id == selectedId } ?: return

        binding.tvMainMatch.text = matchText(round.mainMatch)
        binding.tvSecondMatch.text = matchText(round.secondMatch)
        binding.tvStart.text = getString(R.string.round_start, Ui.formatDate(round.start))
        binding.tvDeadline.text = getString(
            if (round.isClosed) R.string.round_closed else R.string.round_deadline, Ui.formatDate(round.deadline)
        )
        binding.tvOpponent.text = opponentText()
        binding.tvMyTip.text = tipText()
        binding.tvMyPoints.text = pointsText()
        binding.tvMyPoints.visibility = if (result == null) View.GONE else View.VISIBLE

        binding.btnTip.visibility = if (round.isClosed) View.GONE else View.VISIBLE
        binding.btnTip.setText(if (tip == null) R.string.tip_create else R.string.tip_edit)
        binding.btnTips.visibility = if (round.isClosed) View.VISIBLE else View.GONE
    }

    private fun matchText(match: Match): String =
        if (match.homeScore == null || match.awayScore == null) match.title
        else getString(R.string.match_score, match.title, match.homeScore, match.awayScore)

    private fun opponentText(): String {
        val duel = duel ?: return getString(R.string.opponent_not_drawn)
        if (duel.playerB == "") return getString(R.string.opponent_free)

        val iAmA = duel.playerA == Db.myId
        val opponentId = if (iAmA) duel.playerB else duel.playerA
        val nick = users.find { it.id == opponentId }?.nick ?: getString(R.string.deleted_player)
        if (!duel.evaluated) return getString(R.string.opponent, nick)

        val mine = if (iAmA) duel.pointsA else duel.pointsB
        val other = if (iAmA) duel.pointsB else duel.pointsA
        return getString(R.string.opponent_result, nick, mine, other)
    }

    private fun tipText(): String {
        val tip = tip ?: return getString(R.string.tip_missing)
        val scorers = tip.scorers.joinToString(", ") { id -> skaters.find { it.id == id }?.name ?: "?" }
        var text = getString(
            R.string.tip_summary, tip.mainHome, tip.mainAway, scorers, tip.secondHome, tip.secondAway
        )
        if (tip.answer != "") text += "\n" + getString(R.string.tip_answer, tip.answer)
        if (tip.powerPlay) text += "\n" + getString(R.string.tip_power_play)
        return text
    }

    private fun pointsText(): String {
        val result = result ?: return ""
        if (result.bench) return getString(R.string.points_bench, result.total)
        var text = getString(
            R.string.points_summary,
            result.total, result.mainPoints, result.scorerPoints, result.secondPoints, result.questionPoints
        )
        if (result.powerPlay) text += "\n" + getString(R.string.points_doubled)
        return text
    }

    private fun logError(error: Exception?) {
        Log.w("RoundFragment", "Data se nepodařilo načíst", error)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
