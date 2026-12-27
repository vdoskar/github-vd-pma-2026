package com.example.a17lbctipovacka.admin

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.ActivityEditUserBinding

/** Přidání, úprava a smazání hráče tipovačky. */
class EditUserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditUserBinding
    private var userId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        userId = intent.getStringExtra(EXTRA_ID).orEmpty()

        binding.btnSave.setOnClickListener { save() }
        binding.btnDelete.setOnClickListener { confirmDelete() }
        binding.btnBack.setOnClickListener { finish() }

        // Vlastní účet nejde smazat ani mu odebrat roli, aby tipovačka nezůstala bez správce
        val mine = userId == Db.myId
        binding.btnDelete.visibility = if (userId == "" || mine) View.GONE else View.VISIBLE
        binding.cbAdmin.isEnabled = userId != "" && !mine

        // Po otočení displeje si rozepsané hodnoty obnoví prvky samy
        if (userId != "" && savedInstanceState == null) loadUser()
    }

    private fun loadUser() {
        Db.users.document(userId).get()
            .addOnSuccessListener(this) { document ->
                val user = User.from(document)
                binding.etNick.setText(user.nick)
                binding.cbAdmin.isChecked = user.isAdmin
            }
            .addOnFailureListener(this) { Ui.showError(this, R.string.load_failed, it) }
    }

    private fun save() {
        val nick = binding.etNick.text.toString().trim()
        if (nick == "") {
            Ui.showMessage(this, R.string.fill_everything)
            return
        }
        val role = if (binding.cbAdmin.isChecked) User.ROLE_ADMIN else User.ROLE_PLAYER
        val task =
            if (userId == "") {
                // Hráč bez účtu: objeví se v losování a žebříčku, ale nemůže se přihlásit
                Db.users.document().set(
                    mapOf("nick" to nick, "role" to User.ROLE_PLAYER, "powerPlayRounds" to emptyList<String>())
                )
            } else {
                Db.users.document(userId).update(mapOf("nick" to nick, "role" to role))
            }
        task.addOnSuccessListener(this) { finish() }
            .addOnFailureListener(this) { Ui.showError(this, R.string.save_failed, it) }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_user)
            .setMessage(R.string.delete_user_question)
            .setPositiveButton(R.string.delete) { _, _ ->
                Db.users.document(userId).delete()
                    .addOnSuccessListener(this) { finish() }
                    .addOnFailureListener(this) { Ui.showError(this, R.string.save_failed, it) }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    companion object {
        const val EXTRA_ID = "id"
    }
}
