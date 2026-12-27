package com.example.a17lbctipovacka.admin

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.DemoData
import com.example.a17lbctipovacka.data.Draw
import com.example.a17lbctipovacka.databinding.ActivityAdminBinding
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeoutException
import kotlinx.coroutines.launch

/** Rozcestník správce. Změny povoluje server jen účtu s rolí admin. */
class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRounds.setOnClickListener { startActivity(Intent(this, RoundsActivity::class.java)) }
        binding.btnSkaters.setOnClickListener { startActivity(Intent(this, SkatersActivity::class.java)) }
        binding.btnUsers.setOnClickListener { startActivity(Intent(this, UsersActivity::class.java)) }
        binding.btnDraw.setOnClickListener { askForRounds() }
        binding.btnDemo.setOnClickListener {
            confirm(R.string.demo_create, R.string.demo_create_question) { createDemo() }
        }
        binding.btnDeleteDemo.setOnClickListener {
            confirm(R.string.demo_delete, R.string.demo_delete_question) {
                run(R.string.demo_deleted) { DemoData.delete() }
            }
        }
        binding.btnBack.setOnClickListener { finish() }
    }

    /** Zeptá se, na kolik kol se má losovat. */
    private fun askForRounds() {
        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_NUMBER
        input.hint = getString(R.string.draw_hint)
        AlertDialog.Builder(this)
            .setTitle(R.string.draw_title)
            .setMessage(R.string.draw_question)
            .setView(input)
            .setPositiveButton(R.string.draw_confirm) { _, _ ->
                val rounds = input.text.toString().toIntOrNull()
                if (rounds == null || rounds !in 1..MAX_ROUNDS) {
                    Ui.showMessage(this, R.string.draw_invalid)
                } else {
                    draw(rounds)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun draw(rounds: Int) {
        run(R.string.draw_done) {
            val playerIds = Db.await(Db.users.get()).documents.map { it.id }
            Draw.save(playerIds, rounds)
        }
    }

    private fun createDemo() {
        lifecycleScope.launch {
            setLoading(true)
            try {
                // Ukázka se nesmí smíchat se skutečnými koly
                if (DemoData.create()) Ui.showMessage(this@AdminActivity, R.string.demo_created)
                else Ui.showMessage(this@AdminActivity, R.string.demo_not_empty)
            } catch (e: ExecutionException) {
                Ui.showError(this@AdminActivity, R.string.save_failed, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@AdminActivity, R.string.no_connection, e)
            } finally {
                setLoading(false)
            }
        }
    }

    /** Spustí operaci s databází, během ní ukáže ProgressBar a na konci zprávu. */
    private fun run(successMessage: Int, action: suspend () -> Unit) {
        lifecycleScope.launch {
            setLoading(true)
            try {
                action()
                Ui.showMessage(this@AdminActivity, successMessage)
            } catch (e: ExecutionException) {
                Ui.showError(this@AdminActivity, R.string.save_failed, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@AdminActivity, R.string.no_connection, e)
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        for (button in listOf(binding.btnDraw, binding.btnDemo, binding.btnDeleteDemo)) {
            button.isEnabled = !loading
        }
    }

    private fun confirm(title: Int, message: Int, action: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.yes) { _, _ -> action() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private companion object {
        const val MAX_ROUNDS = 60
    }
}
