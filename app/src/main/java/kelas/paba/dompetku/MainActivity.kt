package kelas.paba.dompetku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge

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

}
