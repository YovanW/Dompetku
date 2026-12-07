package kelas.paba.dompetku

import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Income : AppCompatActivity() {
    private lateinit var sp: SharedPreferences
    private lateinit var adapter: AdapterIncome
    private val gson = Gson()

    private val semuaIncome = ArrayList<dcIncome>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_income)

        findViewById<Button>(R.id.btnKembaliIncome).setOnClickListener { finish() }

        // supaya tombol tidak tertutup status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        sp = getSharedPreferences("dataDompetku", MODE_PRIVATE)
        muatData()

        adapter = AdapterIncome(
            semuaIncome,
            onUbah = { tampilkanForm(it) },
            onHapus = { konfirmasiHapus(it) }
        )

        val rvIncome = findViewById<RecyclerView>(R.id.rvIncome)
        rvIncome.layoutManager = LinearLayoutManager(this)
        rvIncome.adapter = adapter

        findViewById<Button>(R.id.btnTambahIncome).setOnClickListener {
            tampilkanForm(null)
        }

        findViewById<Button>(R.id.btnKembaliIncome).setOnClickListener { finish() }

        val editId = intent.getLongExtra("EDIT_ID", -1L)
        if (editId != -1L && savedInstanceState == null) {
            semuaIncome.find { it.id == editId }?.let { tampilkanForm(it) }
        }
    }

    private fun hariIni(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun muatData() {
        val json = sp.getString("spIncome", null) ?: return
        val type = object : TypeToken<ArrayList<dcIncome>>() {}.type
        val hasil: ArrayList<dcIncome> = gson.fromJson(json, type)
        semuaIncome.clear()
        semuaIncome.addAll(hasil)
    }

    private fun simpanKeSP() {
        sp.edit().putString("spIncome", gson.toJson(semuaIncome)).apply()
    }

    private fun perbaruiTampilan() {
        adapter.notifyDataSetChanged()
    }

    // lama == null berarti tambah baru, selain itu ubah data
    private fun tampilkanForm(lama: dcIncome?) {
        val pilihan = KategoriStore.namaUntuk(this, KategoriStore.INCOME).toMutableList()
        // kategori lama yang sudah dihapus dari master tetap bisa dipilih
        lama?.kategori?.let { if (it !in pilihan) pilihan.add(it) }

        if (pilihan.isEmpty()) {
            Toast.makeText(this, "Tambahkan kategori Income dulu", Toast.LENGTH_SHORT).show()
            return
        }

        val view: View = layoutInflater.inflate(R.layout.dialog_income, null)
        val etNama = view.findViewById<EditText>(R.id.etNamaIncome)
        val etJumlah = view.findViewById<EditText>(R.id.etJumlahIncome)
        val etDeskripsi = view.findViewById<EditText>(R.id.etDeskripsiIncome)
        val spnKategori = view.findViewById<Spinner>(R.id.spnKategoriIncome)

        spnKategori.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, pilihan)

        if (lama != null) {
            etNama.setText(lama.nama)
            etJumlah.setText(lama.jumlah.toString())
            etDeskripsi.setText(lama.deskripsi)
            lama.kategori?.let { spnKategori.setSelection(pilihan.indexOf(it)) }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (lama == null) "Tambah Income" else "Ubah Income")
            .setView(view)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        // listener dipasang di sini agar dialog tidak tertutup kalau input salah
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nama = etNama.text.toString().trim()
                val jumlah = etJumlah.text.toString().toLongOrNull()
                val deskripsi = etDeskripsi.text.toString().trim()
                val kategori = spnKategori.selectedItem.toString()

                if (nama.isEmpty()) {
                    etNama.error = "Nama wajib diisi"
                    return@setOnClickListener
                }
                if (jumlah == null || jumlah <= 0) {
                    etJumlah.error = "Jumlah harus lebih dari 0"
                    return@setOnClickListener
                }

                if (lama == null) {
                    semuaIncome.add(
                        dcIncome(
                            System.currentTimeMillis(), nama, jumlah, deskripsi,
                            hariIni(), kategori
                        )
                    )
                } else {
                    lama.nama = nama
                    lama.jumlah = jumlah
                    lama.deskripsi = deskripsi
                    lama.kategori = kategori
                }

                simpanKeSP()
                perbaruiTampilan()
                Toast.makeText(this, "Income disimpan", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun konfirmasiHapus(item: dcIncome) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus Data")
            .setMessage("Apakah Anda yakin ingin menghapus ${item.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                semuaIncome.removeAll { it.id == item.id }
                simpanKeSP()
                perbaruiTampilan()
                Toast.makeText(this, "${item.nama} berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}