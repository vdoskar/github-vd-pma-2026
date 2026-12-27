package com.example.a17lbctipovacka.admin

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Evaluation
import com.example.a17lbctipovacka.data.Result
import com.example.a17lbctipovacka.data.Round
import com.example.a17lbctipovacka.data.Skater
import com.example.a17lbctipovacka.data.Tip
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.ActivityResultBinding
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeoutException
import kotlinx.coroutines.launch

/** Zadání výsledku kola. Po uložení se samy spočítají body, duely i žebříček. */
class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private lateinit var round: Round
    private var skaters = emptyList<Skater>()
    private var users = emptyList<User>()
    private var tips = emptyList<Tip>()

    // Rozepsané hodnoty, klíčem je ID hokejisty nebo hráče tipovačky
    private val goals = mutableMapOf<String, Int>()
    private val assists = mutableMapOf<String, Int>()
    private val questionPoints = mutableMapOf<String, Int>()

    private val adapter = CounterAdapter(
        onFirstClick = { row ->
            if (skaters.any { it.id == row.id }) addOne(goals, row.id, MAX_COUNT)
            else addOne(questionPoints, row.id, round.questionPoints)
        },
        onSecondClick = { row -> addOne(assists, row.id, MAX_COUNT) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        binding.btnBack.setOnClickListener { finish() }
        binding.btnEvaluate.setOnClickListener { evaluate() }
        loadData(intent.getStringExtra(EXTRA_ID).orEmpty())
    }

    private fun loadData(roundId: String) {
        lifecycleScope.launch {
            try {
                round = Round.from(Db.await(Db.rounds.document(roundId).get()))
                binding.tvTitle.text = getString(R.string.result_title, round.number)
                binding.tvMainMatch.text = round.mainMatch.title
                binding.tvSecondMatch.text = round.secondMatch.title
                // Před uzávěrkou se tipy ještě mění a server je nevydá ani správci
                if (!round.isClosed) {
                    Ui.showMessage(this@ResultActivity, R.string.round_not_closed)
                    return@launch
                }

                skaters = Db.await(Db.skaters.orderBy("number").get()).documents.map { Skater.from(it) }
                users = Db.await(Db.users.get()).documents.map { User.from(it) }
                tips = Db.await(Db.tips(roundId).get()).documents.map { Tip.from(it) }

                // Při opravě výsledku se předvyplní, co už bylo zadané
                goals.putAll(round.goals)
                assists.putAll(round.assists)
                val results = Db.await(Db.results.whereEqualTo("roundId", roundId).get())
                    .documents.map { Result.from(it) }
                for (result in results) questionPoints[result.userId] = result.questionPoints
                showScore(binding.etMainHome, round.mainMatch.homeScore)
                showScore(binding.etMainAway, round.mainMatch.awayScore)
                showScore(binding.etSecondHome, round.secondMatch.homeScore)
                showScore(binding.etSecondAway, round.secondMatch.awayScore)
                showRows()
                binding.btnEvaluate.isEnabled = true
            } catch (e: ExecutionException) {
                Ui.showError(this@ResultActivity, R.string.load_failed, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@ResultActivity, R.string.no_connection, e)
            }
        }
    }

    private fun showScore(editText: EditText, score: Int?) {
        if (score != null) editText.setText(score.toString())
    }

    /** Přičte jedničku, po dosažení maxima začne znovu od nuly. */
    private fun addOne(counts: MutableMap<String, Int>, id: String, max: Int) {
        val count = counts[id] ?: 0
        counts[id] = if (count >= max) 0 else count + 1
        showRows()
    }

    /** Nejdřív hokejisté, pod nimi odpovědi na doplňující otázku. */
    private fun showRows() {
        val skaterRows = skaters.map {
            CounterRow(
                id = it.id,
                title = it.label,
                first = getString(R.string.goals_count, goals[it.id] ?: 0),
                second = getString(R.string.assists_count, assists[it.id] ?: 0)
            )
        }
        val answerRows = if (round.question == "") emptyList() else tips.map { tip ->
            val nick = users.find { it.id == tip.userId }?.nick ?: getString(R.string.deleted_player)
            CounterRow(
                id = tip.userId,
                title = getString(R.string.player_answer, nick, tip.answer),
                first = getString(R.string.points_count, questionPoints[tip.userId] ?: 0),
                second = ""
            )
        }
        adapter.submitList(skaterRows + answerRows)
    }

    private fun evaluate() {
        val mainHome = binding.etMainHome.text.toString().toIntOrNull()
        val mainAway = binding.etMainAway.text.toString().toIntOrNull()
        val secondHome = binding.etSecondHome.text.toString().toIntOrNull()
        val secondAway = binding.etSecondAway.text.toString().toIntOrNull()
        if (mainHome == null || mainAway == null || secondHome == null || secondAway == null) {
            Ui.showMessage(this, R.string.fill_scores)
            return
        }
        if (mainHome == mainAway || secondHome == secondAway) {
            Ui.showMessage(this, R.string.no_draw)
            return
        }

        // copy vytvoří kopii kola s doplněným výsledkem
        val finished = round.copy(
            mainMatch = round.mainMatch.copy(homeScore = mainHome, awayScore = mainAway),
            secondMatch = round.secondMatch.copy(homeScore = secondHome, awayScore = secondAway),
            goals = goals.filter { it.value > 0 },
            assists = assists.filter { it.value > 0 }
        )
        lifecycleScope.launch {
            binding.btnEvaluate.isEnabled = false
            try {
                Evaluation.evaluate(finished, questionPoints)
                Ui.showMessage(this@ResultActivity, R.string.round_evaluated)
                finish()
            } catch (e: ExecutionException) {
                Ui.showError(this@ResultActivity, R.string.save_failed, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@ResultActivity, R.string.no_connection, e)
            } finally {
                binding.btnEvaluate.isEnabled = true
            }
        }
    }

    companion object {
        const val EXTRA_ID = "id"
        private const val MAX_COUNT = 9
    }
}
