package com.example.a17lbctipovacka

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.a17lbctipovacka.databinding.ActivityLoginBinding
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth

/** Přihlášení e-mailem a heslem. Heslo ověřuje Firebase, aplikace si ho neukládá. */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { login() }
        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        // S prázdným textem by Firebase vyhodila výjimku
        if (email == "" || password == "") {
            Ui.showMessage(this, R.string.fill_everything)
            return
        }

        binding.btnLogin.isEnabled = false
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(this) {
                startActivity(Intent(this, MainActivity::class.java))
                finish() // aby se tlačítkem zpět nešlo vrátit na přihlášení
            }
            .addOnFailureListener(this) { error ->
                binding.btnLogin.isEnabled = true
                val message =
                    if (error is FirebaseNetworkException) R.string.no_connection else R.string.login_failed
                Ui.showError(this, message, error)
            }
    }
}
