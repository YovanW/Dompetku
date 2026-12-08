package kelas.paba.dompetku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.auth

class Login : AppCompatActivity() {
    private val auth = Firebase.auth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // sudah login sebelumnya, langsung ke dashboard
        if (auth.currentUser != null) {
            keDashboard()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        findViewById<Button>(R.id.btnKeRegister).setOnClickListener {
            startActivity(Intent(this, Register::class.java))
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            if (email.isEmpty()) {
                etEmail.error = "Email wajib diisi"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                etPassword.error = "Password wajib diisi"
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    // ambil data akun ini dari cloud dulu, lalu buka dashboard
                    CloudStore.ambilDariCloud(this) { ok, pesan ->
                        if (!ok) Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
                        keDashboard()
                    }
                }
                .addOnFailureListener { e ->
                    btnLogin.isEnabled = true
                    val pesan = when (e) {
                        is FirebaseAuthInvalidUserException,
                        is FirebaseAuthInvalidCredentialsException -> "Email atau password salah"
                        else -> "Login gagal: ${e.message}"
                    }
                    Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun keDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}