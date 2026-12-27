package com.example.a17lbctipovacka

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Round
import com.example.a17lbctipovacka.data.Scoring
import com.example.a17lbctipovacka.data.Skater
import com.example.a17lbctipovacka.data.Tip
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.ActivityTipBinding
import com.google.firebase.firestore.FieldValue
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeoutException
import kotlinx.coroutines.launch

/** Formulář tipu. Číslo kola dostane přes Intent, uložený tip jde do uzávěrky měnit. */
class TipActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTipBinding
    private lateinit var round: Round
    private var skaters = emptyList<Skater>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTipBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnBack.setOnClickListener { finish() }
        binding.btnSaveTip.setOnClickListener { saveTip() }

        val roundId = intent.getStringExtra(EXTRA_ROUND).orEmpty()
        if (roundId == "") {
            finish()
            return
        }
        loadData(roundId)
    }

    private fun loadData(roundId: String) {
        lifecycleScope.launch {
            try {
                round = Round.from(Db.await(Db.rounds.document(roundId).get()))
                skaters = Db.await(Db.skaters.orderBy("number").get()).documents.map { Skater.from(it) }
                val user = User.from(Db.await(Db.users.document(Db.myId).get()))
                val document = Db.await(Db.tips(roundId).document(Db.myId).get())
                val tip = if (document.exists()) Tip.from(document) else null
                showForm(user, tip)
            } catch (e: ExecutionException) {
                Ui.showError(this@TipActivity, R.string.load_failed, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@TipActivity, R.string.no_connection, e)
            }
        }
    }

    /** Vyplní formulář, u uloženého tipu i s hodnotami. */
    private fun showForm(user: User, tip: Tip?) {
        binding.tvTitle.text = getString(R.string.round_title, round.number)
        binding.tvDeadline.text = getString(R.string.round_deadline, Ui.formatDate(round.deadline))
        binding.tvMainMatch.text = round.mainMatch.title
        binding.tvSecondMatch.text = round.secondMatch.title

        showScorer(binding.spinnerScorer1, binding.ivScorer1, tip?.scorers?.getOrNull(0))
        showScorer(binding.spinnerScorer2, binding.ivScorer2, tip?.scorers?.getOrNull(1))
        showScorer(binding.spinnerScorer3, binding.ivScorer3, tip?.scorers?.getOrNull(2))

        // Doplňující otázka není v každém kole
        binding.layoutQuestion.visibility = if (round.question == "") View.GONE else View.VISIBLE
        binding.tvQuestion.text = getString(R.string.question_text, round.question, round.questionPoints)

        // Power-play v tomto kole se do použitých nepočítá, aby šlo zapnuté zase vypnout
        val used = user.powerPlayRounds.filter { it != round.id }.size
        val left = Scoring.MAX_POWER_PLAYS - used
        binding.switchPowerPlay.text = getString(R.string.power_play_left, left)
        binding.switchPowerPlay.isEnabled = left > 0

        if (tip != null) {
            binding.etMainHome.setText(tip.mainHome.toString())
            binding.etMainAway.setText(tip.mainAway.toString())
            binding.etSecondHome.setText(tip.secondHome.toString())
            binding.etSecondAway.setText(tip.secondAway.toString())
            binding.etAnswer.setText(tip.answer)
            binding.switchPowerPlay.isChecked = tip.powerPlay
        }
        binding.btnSaveTip.isEnabled = true
    }

    /** Naplní výběr střelce. První položka je prázdná, ostatní jsou hokejisté ze soupisky. */
    private fun showScorer(spinner: Spinner, imageView: ImageView, selectedId: String?) {
        val labels = listOf(getString(R.string.choose_scorer)) + skaters.map { it.label }
        // indexOfFirst vrátí -1, když nic nenajde, takže +1 dá správně prázdnou položku
        Ui.fillSpinner(spinner, labels, skaters.indexOfFirst { it.id == selectedId } + 1)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                Ui.showPhoto(imageView, if (position == 0) "" else skaters[position - 1].photo)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun readNumber(editText: EditText): Int? = editText.text.toString().toIntOrNull()

    private fun saveTip() {
        val mainHome = readNumber(binding.etMainHome)
        val mainAway = readNumber(binding.etMainAway)
        val secondHome = readNumber(binding.etSecondHome)
        val secondAway = readNumber(binding.etSecondAway)
        if (mainHome == null || mainAway == null || secondHome == null || secondAway == null) {
            Ui.showMessage(this, R.string.fill_scores)
            return
        }
        // Počítá se výsledek včetně nájezdů, takže zápas remízou skončit nemůže
        if (mainHome == mainAway || secondHome == secondAway) {
            Ui.showMessage(this, R.string.no_draw)
            return
        }

        val scorers = mutableListOf<String>()
        for (spinner in listOf(binding.spinnerScorer1, binding.spinnerScorer2, binding.spinnerScorer3)) {
            val position = spinner.selectedItemPosition
            if (position > 0) scorers.add(skaters[position - 1].id)
        }
        // distinct odstraní opakování, takže stejný hráč dvakrát neprojde
        if (scorers.distinct().size != Scoring.SCORERS_COUNT) {
            Ui.showMessage(this, R.string.choose_three_scorers)
            return
        }

        val tip = Tip(
            userId = Db.myId,
            mainHome = mainHome,
            mainAway = mainAway,
            secondHome = secondHome,
            secondAway = secondAway,
            scorers = scorers,
            answer = binding.etAnswer.text.toString().trim(),
            powerPlay = binding.switchPowerPlay.isChecked
        )
        lifecycleScope.launch {
            binding.btnSaveTip.isEnabled = false
            try {
                // Tip a seznam použitých power-play se uloží najednou, aby si neodporovaly
                val batch = Db.firestore.batch()
                batch.set(Db.tips(round.id).document(Db.myId), tip.toMap())
                batch.update(
                    Db.users.document(Db.myId), "powerPlayRounds",
                    if (tip.powerPlay) FieldValue.arrayUnion(round.id) else FieldValue.arrayRemove(round.id)
                )
                Db.await(batch.commit())
                Ui.showMessage(this@TipActivity, R.string.tip_saved)
                finish()
            } catch (e: ExecutionException) {
                // Nejčastější důvod: mezitím nastala uzávěrka a server zápis odmítl
                Ui.showError(this@TipActivity, R.string.tip_rejected, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@TipActivity, R.string.no_connection, e)
            } finally {
                binding.btnSaveTip.isEnabled = true
            }
        }
    }

    companion object {
        const val EXTRA_ROUND = "round_id"
    }
}
