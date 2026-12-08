package kelas.paba.dompetku

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
            setContentView(R.layout.dashboard)

        val _btnTransaction = findViewById<Button>(R.id.Transaction)
        val _btnLaporan = findViewById<Button>(R.id.Laporan)

        findViewById<Button>(R.id.btnKategori).setOnClickListener {
            startActivity(Intent(this, Kategori::class.java))
        }
        findViewById<Button>(R.id.Income).setOnClickListener {
            startActivity(Intent(this, Income::class.java))
        }
        findViewById<Button>(R.id.Expense).setOnClickListener {
            startActivity(Intent(this, Expense::class.java))
        }
        findViewById<Button>(R.id.Transaction).setOnClickListener {
            startActivity(Intent(this, Transaksi::class.java))
        }
        findViewById<Button>(R.id.Laporan).setOnClickListener {
            startActivity(Intent(this, Laporan::class.java))
        }
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            Firebase.auth.signOut()
            // kosongkan riwayat layar supaya tombol Back tidak kembali ke dashboard
            startActivity(
                Intent(this, Login::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            val belum = CloudStore.jumlahBelumSync(this)
            if (belum > 0) {
                AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage(
                        "Ada $belum perubahan yang belum ter-sync. Data lokal akan dihapus saat " +
                                "logout dan tidak bisa dikembalikan. Lanjutkan?"
                    )
                    .setPositiveButton("Logout") { _, _ -> keluar() }
                    .setNegativeButton("Batal", null)
                    .show()
            } else {
                keluar()
            }
        }

    }

    override fun onResume() {
        super.onResume()
        tampilkanRingkasan()
    }

    private fun tampilkanRingkasan() {
        val income = DataStore.totalIncome(this)
        val expense = DataStore.totalExpense(this)
        findViewById<TextView>(R.id.tvSaldo).text = "Saldo: ${DataStore.rupiah(income - expense)}"
        findViewById<TextView>(R.id.tvIncome).text = "Income: ${DataStore.rupiah(income)}"
        findViewById<TextView>(R.id.tvExpense).text = "Expense: ${DataStore.rupiah(expense)}"
    }

    private fun keluar() {
        CloudStore.bersihkanLokal(this)
        Firebase.auth.signOut()
        startActivity(
            Intent(this, Login::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
    }
}
