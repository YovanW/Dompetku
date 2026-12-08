package kelas.paba.dompetku

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore

class Register : AppCompatActivity() {
    private val auth = Firebase.auth
    private val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val etNama = findViewById<EditText>(R.id.etNama)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etKonfirmasi = findViewById<EditText>(R.id.etKonfirmasi)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        findViewById<Button>(R.id.btnKembaliRegister).setOnClickListener { finish() }

        btnRegister.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val konfirmasi = etKonfirmasi.text.toString()

            if (nama.isEmpty()) {
                etNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Format email tidak valid"
                return@setOnClickListener
            }
            if (password.length < 6) {
                etPassword.error = "Password minimal 6 karakter"
                return@setOnClickListener
            }
            if (password != konfirmasi) {
                etKonfirmasi.error = "Konfirmasi password tidak sama"
                return@setOnClickListener
            }

            btnRegister.isEnabled = false
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { hasil ->
                    val uid = hasil.user!!.uid
                    val profil = hashMapOf<String, Any>(
                        "nama" to nama,
                        "email" to email,
                        "dibuat" to FieldValue.serverTimestamp()
                    )
                    db.collection("users").document(uid).set(profil)
                        .addOnSuccessListener {
                            Toast.makeText(
                                this, "Registrasi berhasil, silakan login", Toast.LENGTH_SHORT
                            ).show()
                            // akun otomatis login setelah dibuat, keluarkan dulu supaya
                            // alur login dengan akun terdaftar bisa dicoba
                            auth.signOut()
                            finish()
                        }
                        .addOnFailureListener { e ->
                            Log.e("Register", "Gagal simpan profil: ${e.message}")
                            Toast.makeText(
                                this,
                                "Akun dibuat, tetapi profil gagal disimpan: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                            auth.signOut()
                            finish()
                        }
                }
                .addOnFailureListener { e ->
                    btnRegister.isEnabled = true
                    val pesan = when (e) {
                        is FirebaseAuthUserCollisionException -> "Email sudah terdaftar"
                        else -> "Registrasi gagal: ${e.message}"
                    }
                    Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
                }
        }
    }
}