package kelas.paba.dompetku

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar
import java.util.Locale

class Laporan : AppCompatActivity() {
    private var tahun = 0
    private var bulan = 0   // 1 sampai 12

    private val namaBulan = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_laporan)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnKembaliLaporan).setOnClickListener { finish() }

        // mulai dari bulan ini, atau bulan terakhir yang dilihat sebelum layar diputar
        val sekarang = Calendar.getInstance()
        tahun = savedInstanceState?.getInt("tahun") ?: sekarang.get(Calendar.YEAR)
        bulan = savedInstanceState?.getInt("bulan") ?: (sekarang.get(Calendar.MONTH) + 1)

        findViewById<Button>(R.id.btnSebelumnya).setOnClickListener { geser(-1) }
        findViewById<Button>(R.id.btnBerikutnya).setOnClickListener { geser(1) }

        tampilkan()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tahun", tahun)
        outState.putInt("bulan", bulan)
    }

    private fun geser(arah: Int) {
        bulan += arah
        if (bulan > 12) {
            bulan = 1
            tahun++
        } else if (bulan < 1) {
            bulan = 12
            tahun--
        }
        tampilkan()
    }

    private fun tampilkan() {
        // tanggal disimpan sebagai yyyy-MM-dd, jadi cukup cocokkan awalannya
        val kunci = String.format(Locale.US, "%04d-%02d", tahun, bulan)
        val transaksi = DataStore.semuaTransaksi(this).filter { it.tanggal.startsWith(kunci) }

        val income = transaksi.filter { it.tipe == KategoriStore.INCOME }.sumOf { it.jumlah }
        val expense = transaksi.filter { it.tipe == KategoriStore.EXPENSE }.sumOf { it.jumlah }
        val selisih = income - expense

        findViewById<TextView>(R.id.tvPeriode).text = "${namaBulan[bulan - 1]} $tahun"
        findViewById<TextView>(R.id.tvPemasukan).text = DataStore.rupiah(income)
        findViewById<TextView>(R.id.tvPengeluaran).text = DataStore.rupiah(expense)

        val tvSelisih = findViewById<TextView>(R.id.tvSelisih)
        tvSelisih.text = DataStore.rupiah(selisih)
        tvSelisih.setTextColor(Color.parseColor(if (selisih >= 0) "#2E7D32" else "#C62828"))

        findViewById<TextView>(R.id.tvJumlahTransaksi).text = "${transaksi.size} transaksi"
    }
}