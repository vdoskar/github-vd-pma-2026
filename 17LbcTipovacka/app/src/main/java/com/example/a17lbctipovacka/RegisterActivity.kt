package com.example.a17lbctipovacka

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.ActivityRegisterBinding
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

/**
 * Registrace má dva kroky: účet ve Firebase Authentication (e-mail a heslo)
 * a dokument v kolekci users (přezdívka a role), protože Authentication role nezná.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnCreateAccount.setOnClickListener { register() }
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun register() {
        val nick = binding.etNick.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        if (nick == "" || email == "" || password == "") {
            Ui.showMessage(this, R.string.fill_everything)
            return
        }

        binding.btnCreateAccount.isEnabled = false
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(this) { saveUser(nick) }
            .addOnFailureListener(this) { error ->
                binding.btnCreateAccount.isEnabled = true
                // Slabé heslo je zvláštní druh neplatných údajů, proto se testuje dřív
                val message = when (error) {
                    is FirebaseAuthWeakPasswordException -> R.string.weak_password
                    is FirebaseAuthInvalidCredentialsException -> R.string.invalid_email
                    is FirebaseAuthUserCollisionException -> R.string.email_used
                    is FirebaseNetworkException -> R.string.no_connection
                    else -> R.string.register_failed
                }
                Ui.showError(this, message, error)
            }
    }

    /** Uloží profil. Firebase nový účet rovnou přihlásila, takže Db.myId už je vyplněné. */
    private fun saveUser(nick: String) {
        val user = mapOf(
            "nick" to nick,
            "role" to User.ROLE_PLAYER,
            "powerPlayRounds" to emptyList<String>()
        )
        Db.users.document(Db.myId).set(user)
            .addOnSuccessListener(this) {
                // Přihlašovací obrazovku pod registrací už nepotřebujeme, proto CLEAR_TASK
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
            }
            .addOnFailureListener(this) { error ->
                // Účet bez profilu by nešel používat, proto ho zase smažeme
                FirebaseAuth.getInstance().currentUser?.delete()
                binding.btnCreateAccount.isEnabled = true
                Ui.showError(this, R.string.register_failed, error)
            }
    }
}
