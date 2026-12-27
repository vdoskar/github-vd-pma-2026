package com.example.a16adventofsii

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.a16adventofsii.data.AdventDatabaseInstance
import com.example.a16adventofsii.data.Challenge
import com.example.a16adventofsii.data.Challenges
import com.example.a16adventofsii.data.Progress
import com.example.a16adventofsii.data.ProgressDao
import com.example.a16adventofsii.databinding.ActivityChallengeBinding
import com.example.a16adventofsii.ui.TEST_MODE_KEY
import com.example.a16adventofsii.ui.dataStore
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Obrazovka jedné výzvy. Číslo dne dostane přes Intent, stejně jako EditNoteActivity
 * v 09NoteApp dostává ID poznámky.
 */
class ChallengeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChallengeBinding
    private lateinit var progressDao: ProgressDao
    private lateinit var challenge: Challenge
    private lateinit var progress: Progress // postup uložený v databázi
    private var testMode = false            // zapnutý testovací přepínač dne z kalendáře

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChallengeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Den z Intentu. Když chybí, není co zobrazit a aktivita se zavře.
        val day = intent.getIntExtra(EXTRA_DAY, -1)
        if (day <= 0) {
            finish()
            return
        }
        challenge = Challenges.all[day - 1] // dny jsou od 1, seznam od 0
        showChallenge()

        progressDao = AdventDatabaseInstance.getDatabase(applicationContext).progressDao()
        lifecycleScope.launch {
            // Přepínač nastavuje CalendarFragment, tady ho jen přečteme z DataStore
            testMode = dataStore.data.first()[TEST_MODE_KEY] ?: false

            val savedProgress = progressDao.getProgressByDay(day)
            if (savedProgress == null) {
                // Výzva se otevírá poprvé, proto pro ni v databázi vytvoříme řádek
                progress = Progress(day)
                progressDao.insert(progress)
            } else {
                progress = savedProgress
            }
            showProgress()

            // Tlačítka jsou v layoutu vypnutá a zapnou se až po načtení postupu
            binding.btnCheck.isEnabled = true
            binding.btnHint.isEnabled = true
        }

        binding.btnCheck.setOnClickListener { checkAnswer() }
        binding.btnHint.setOnClickListener { confirmHint() }
        binding.btnShowAnswer.setOnClickListener { showAnswer() }

        // finish() aktivitu zavře a pod ní je pořád otevřený kalendář
        binding.btnBack.setOnClickListener { finish() }
    }

    /** Vyplní texty výzvy. */
    private fun showChallenge() {
        binding.tvTitle.text = getString(R.string.challenge_title, challenge.day, getString(challenge.titleRes))
        binding.tvSubject.setText(challenge.subjectRes)
        binding.tvStory.setText(challenge.storyRes)
        binding.tvTask.setText(challenge.taskRes)
        binding.tvHint.text = getString(R.string.hint_text, getString(challenge.hintRes))
        binding.tvExplanation.setText(challenge.explanationRes)
    }

    /** Ukáže nebo skryje části obrazovky podle toho, jestli je výzva vyřešená a použila se nápověda. */
    private fun showProgress() {
        binding.tvHint.visibility = if (progress.hintUsed) View.VISIBLE else View.GONE
        // V testovacím režimu je místo nápovědy tlačítko, které rovnou ukáže odpověď
        binding.btnHint.visibility = if (progress.hintUsed || testMode) View.GONE else View.VISIBLE
        binding.btnShowAnswer.visibility = if (testMode) View.VISIBLE else View.GONE
        binding.layoutAnswer.visibility = if (progress.solved) View.GONE else View.VISIBLE
        binding.layoutSolved.visibility = if (progress.solved) View.VISIBLE else View.GONE

        binding.ivStar.setImageResource(
            if (progress.hintUsed) R.drawable.ic_star_silver else R.drawable.ic_star_gold
        )
        binding.tvSolved.text = getString(
            if (progress.hintUsed) R.string.solved_silver else R.string.solved_gold, challenge.answer
        )
    }

    private fun checkAnswer() {
        // toIntOrNull vrátí null, když pole neobsahuje číslo (jako v 12aRandomApp)
        val answer = binding.etAnswer.text.toString().toIntOrNull()
        if (answer == null) {
            showMessage(R.string.answer_empty)
            return
        }
        if (answer != challenge.answer) {
            showMessage(R.string.answer_wrong)
            return
        }

        lifecycleScope.launch {
            // copy vytvoří kopii záznamu, ve které se změní jen solved
            progress = progress.copy(solved = true)
            progressDao.update(progress)
            showProgress()

            // Po poslední výzvě ukážeme gratulaci, jinak stačí krátká zpráva
            val solvedCount = progressDao.getAllProgress().first().filter { it.solved }.size
            if (solvedCount == Challenges.all.size) {
                showFinishedDialog()
            } else {
                showMessage(R.string.answer_correct)
            }
        }
    }

    /** Krátká zpráva dole na obrazovce. */
    private fun showMessage(@StringRes message: Int) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    /** Ukáže správnou odpověď při předvádění aplikace. Na hvězdu to nemá vliv. */
    private fun showAnswer() {
        AlertDialog.Builder(this)
            .setTitle(R.string.show_answer)
            .setMessage(getString(R.string.answer_dialog_message, challenge.answer))
            .setPositiveButton(R.string.ok, null)
            .show()
    }

    /** Potvrzovací dialog: nápověda znamená stříbrnou hvězdu místo zlaté. */
    private fun confirmHint() {
        AlertDialog.Builder(this)
            .setTitle(R.string.hint_dialog_title)
            .setMessage(R.string.hint_dialog_message)
            .setPositiveButton(R.string.hint_dialog_yes) { _, _ ->
                lifecycleScope.launch {
                    progress = progress.copy(hintUsed = true)
                    progressDao.update(progress)
                    showProgress()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /** Informační dialog po vyřešení všech 24 výzev. */
    private fun showFinishedDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.finished_title)
            .setMessage(R.string.finished_message)
            .setPositiveButton(R.string.ok, null)
            .show()
    }

    companion object {
        const val EXTRA_DAY = "day"
    }
}
