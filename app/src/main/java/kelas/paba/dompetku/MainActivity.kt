package kelas.paba.dompetku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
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
    }
}
