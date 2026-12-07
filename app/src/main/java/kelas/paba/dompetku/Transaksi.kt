package kelas.paba.dompetku

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Transaksi : AppCompatActivity() {
    private lateinit var adapter: AdapterTransaksi
    private lateinit var etCari: EditText
    private lateinit var spnFilter: Spinner
    private lateinit var spnUrut: Spinner
    private lateinit var tvKosong: TextView

    private var semua: List<dcTransaksi> = emptyList()

    private val opsiFilter = listOf("Semua", KategoriStore.INCOME, KategoriStore.EXPENSE)
    private val opsiUrut = listOf("Terbaru", "Terlama", "Jumlah terbesar", "Jumlah terkecil")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transaksi)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnKembaliTransaksi).setOnClickListener { finish() }

        etCari = findViewById(R.id.etCari)
        spnFilter = findViewById(R.id.spnFilter)
        spnUrut = findViewById(R.id.spnUrut)
        tvKosong = findViewById(R.id.tvKosong)

        adapter = AdapterTransaksi(
            emptyList(),
            onUbah = { ubah(it) },
            onHapus = { konfirmasiHapus(it) }
        )
        val rv = findViewById<RecyclerView>(R.id.rvTransaksi)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        spnFilter.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opsiFilter)
        spnUrut.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opsiUrut)

        val pemicu = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                terapkan()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spnFilter.onItemSelectedListener = pemicu
        spnUrut.onItemSelectedListener = pemicu

        etCari.doAfterTextChanged { terapkan() }
    }

    // dimuat ulang tiap kembali dari Income/Expense supaya perubahan langsung terlihat
    override fun onResume() {
        super.onResume()
        semua = DataStore.semuaTransaksi(this)
        terapkan()
    }

    private fun terapkan() {
        val kataKunci = etCari.text.toString().trim()
        val filterTipe = spnFilter.selectedItem.toString()

        val tersaring = semua.filter { t ->
            (filterTipe == "Semua" || t.tipe == filterTipe) &&
                    (kataKunci.isEmpty() ||
                            t.nama.contains(kataKunci, ignoreCase = true) ||
                            (t.deskripsi ?: "").contains(kataKunci, ignoreCase = true))
        }

        // format tanggal yyyy-MM-dd bisa diurutkan sebagai teks
        val hasil = when (spnUrut.selectedItemPosition) {
            0 -> tersaring.sortedWith(
                compareByDescending<dcTransaksi> { it.tanggal }.thenByDescending { it.id }
            )
            1 -> tersaring.sortedWith(
                compareBy<dcTransaksi> { it.tanggal }.thenBy { it.id }
            )
            2 -> tersaring.sortedByDescending { it.jumlah }
            else -> tersaring.sortedBy { it.jumlah }
        }

        adapter.perbarui(hasil)
        tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    // form ubah sudah ada di Income/Expense, jadi buka layar itu dengan ID transaksinya
    private fun ubah(item: dcTransaksi) {
        val tujuan =
            if (item.tipe == KategoriStore.INCOME) Income::class.java else Expense::class.java
        startActivity(Intent(this, tujuan).putExtra("EDIT_ID", item.id))
    }

    private fun konfirmasiHapus(item: dcTransaksi) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus Data")
            .setMessage("Apakah Anda yakin ingin menghapus ${item.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                if (item.tipe == KategoriStore.INCOME) {
                    val data = DataStore.muatIncome(this)
                    data.removeAll { it.id == item.id }
                    DataStore.simpanIncome(this, data)
                } else {
                    val data = DataStore.muatExpense(this)
                    data.removeAll { it.id == item.id }
                    DataStore.simpanExpense(this, data)
                }
                semua = DataStore.semuaTransaksi(this)
                terapkan()
                Toast.makeText(this, "${item.nama} berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}