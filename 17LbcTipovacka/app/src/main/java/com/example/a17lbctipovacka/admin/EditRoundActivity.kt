package com.example.a17lbctipovacka.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Evaluation
import com.example.a17lbctipovacka.data.Round
import com.example.a17lbctipovacka.databinding.ActivityEditRoundBinding
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeoutException
import kotlinx.coroutines.launch

/** Vytvoření a úprava kola. Výsledek se zadává zvlášť v ResultActivity. */
class EditRoundActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditRoundBinding
    private var roundId = ""
    private var round: Round? = null // null = nové kolo, nebo ještě není načtené

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditRoundBinding.inflate(layoutInflater)
        setContentView(binding.root)
        roundId = intent.getStringExtra(EXTRA_ID).orEmpty()

        binding.btnSave.setOnClickListener { save() }
        binding.btnResult.setOnClickListener {
            startActivity(Intent(this, ResultActivity::class.java).putExtra(ResultActivity.EXTRA_ID, roundId))
        }
        binding.btnDelete.setOnClickListener { confirmDelete() }
        binding.btnBack.setOnClickListener { finish() }

        val visibility = if (roundId == "") View.GONE else View.VISIBLE
        binding.btnResult.visibility = visibility
        binding.btnDelete.visibility = visibility

        if (roundId != "") {
            // Po otočení displeje se kolo načte znovu, ale rozepsaný formulář se nepřepíše
            loadRound(fillForm = savedInstanceState == null)
        } else if (savedInstanceState == null) {
            binding.etMainHome.setText(R.string.default_team)
            suggestNumber()
        }
    }

    /** Novému kolu nabídne číslo o jedno vyšší, než má poslední. */
    private fun suggestNumber() {
        Db.rounds.get().addOnSuccessListener(this) { snapshot ->
            var last = 0
            for (document in snapshot.documents) {
                val number = Round.from(document).number
                if (number > last) last = number
            }
            binding.etNumber.setText((last + 1).toString())
        }
    }

    private fun loadRound(fillForm: Boolean) {
        Db.rounds.document(roundId).get()
            .addOnSuccessListener(this) { document ->
                val round = Round.from(document)
                this.round = round
                if (!fillForm) return@addOnSuccessListener
                binding.etNumber.setText(round.number.toString())
                binding.etStart.setText(Ui.formatDate(round.start))
                binding.etDeadline.setText(Ui.formatDate(round.deadline))
                binding.etMainHome.setText(round.mainMatch.home)
                binding.etMainAway.setText(round.mainMatch.away)
                binding.etSecondHome.setText(round.secondMatch.home)
                binding.etSecondAway.setText(round.secondMatch.away)
                binding.etQuestion.setText(round.question)
                if (round.questionPoints > 0) binding.etQuestionPoints.setText(round.questionPoints.toString())
            }
            .addOnFailureListener(this) { Ui.showError(this, R.string.load_failed, it) }
    }

    private fun save() {
        val number = binding.etNumber.text.toString().toIntOrNull()
        val teams = listOf(binding.etMainHome, binding.etMainAway, binding.etSecondHome, binding.etSecondAway)
            .map { it.text.toString().trim() }
        if (number == null || number < 1 || "" in teams) {
            Ui.showMessage(this, R.string.fill_everything)
            return
        }

        val start = Ui.parseDate(binding.etStart.text.toString())
        val deadlineText = binding.etDeadline.text.toString().trim()
        // Prázdná uzávěrka se dopočítá ze začátku zápasu
        val deadline =
            if (deadlineText == "" && start != null) Round.defaultDeadline(start) else Ui.parseDate(deadlineText)
        if (start == null || deadline == null) {
            Ui.showMessage(this, R.string.invalid_date)
            return
        }

        val question = binding.etQuestion.text.toString().trim()
        val questionPoints = binding.etQuestionPoints.text.toString().toIntOrNull() ?: 0
        if (question != "" && questionPoints < 1) {
            Ui.showMessage(this, R.string.fill_question_points)
            return
        }

        val data = mapOf(
            "number" to number,
            "start" to start,
            "deadline" to deadline,
            "mainHome" to teams[0],
            "mainAway" to teams[1],
            "secondHome" to teams[2],
            "secondAway" to teams[3],
            "question" to question,
            "questionPoints" to questionPoints
        )
        lifecycleScope.launch {
            binding.btnSave.isEnabled = false
            try {
                // Duely se s kolem párují podle čísla, proto musí být číslo jedinečné
                val sameNumber = Db.await(Db.rounds.whereEqualTo("number", number).get()).documents
                if (sameNumber.any { it.id != roundId }) {
                    Ui.showMessage(this@EditRoundActivity, R.string.number_used)
                } else if (round?.evaluated == true && round?.number != number) {
                    Ui.showMessage(this@EditRoundActivity, R.string.number_locked)
                } else {
                    if (roundId == "") {
                        Db.await(Db.rounds.document().set(data + mapOf("evaluated" to false)))
                    } else {
                        // update změní jen uvedená pole, takže zadaný výsledek zůstane
                        Db.await(Db.rounds.document(roundId).update(data))
                    }
                    finish()
                }
            } catch (e: ExecutionException) {
                Ui.showError(this@EditRoundActivity, R.string.save_failed, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@EditRoundActivity, R.string.no_connection, e)
            } finally {
                binding.btnSave.isEnabled = true
            }
        }
    }

    private fun confirmDelete() {
        val round = round ?: return
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_round)
            .setMessage(R.string.delete_round_question)
            .setPositiveButton(R.string.delete) { _, _ -> delete(round) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun delete(round: Round) {
        lifecycleScope.launch {
            try {
                Evaluation.deleteRound(round)
                finish()
            } catch (e: ExecutionException) {
                Ui.showError(this@EditRoundActivity, R.string.save_failed, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@EditRoundActivity, R.string.no_connection, e)
            }
        }
    }

    companion object {
        const val EXTRA_ID = "id"
    }
}
