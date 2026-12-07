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

class Expense : AppCompatActivity() {
    private lateinit var sp: SharedPreferences
    private lateinit var adapter: AdapterExpense
    private val gson = Gson()

    private val semuaExpense = ArrayList<dcExpense>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_expense)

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

        adapter = AdapterExpense(
            semuaExpense,
            onUbah = { tampilkanForm(it) },
            onHapus = { konfirmasiHapus(it) }
        )

        val rvExpense = findViewById<RecyclerView>(R.id.rvExpense)
        rvExpense.layoutManager = LinearLayoutManager(this)
        rvExpense.adapter = adapter

        findViewById<Button>(R.id.btnTambahExpense).setOnClickListener {
            tampilkanForm(null)
        }

        findViewById<Button>(R.id.btnKembaliExpense).setOnClickListener { finish() }

        val editId = intent.getLongExtra("EDIT_ID", -1L)
        if (editId != -1L && savedInstanceState == null) {
            semuaExpense.find { it.id == editId }?.let { tampilkanForm(it) }
        }
    }

    private fun hariIni(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun muatData() {
        val json = sp.getString("spExpense", null) ?: return
        val type = object : TypeToken<ArrayList<dcExpense>>() {}.type
        val hasil: ArrayList<dcExpense> = gson.fromJson(json, type)
        semuaExpense.clear()
        semuaExpense.addAll(hasil)
    }

    private fun simpanKeSP() {
        sp.edit().putString("spExpense", gson.toJson(semuaExpense)).apply()
    }

    private fun perbaruiTampilan() {
        adapter.notifyDataSetChanged()
    }

    // lama == null berarti tambah baru, selain itu ubah data
    private fun tampilkanForm(lama: dcExpense?) {
        val pilihan = KategoriStore.namaUntuk(this, KategoriStore.EXPENSE).toMutableList()
        // kategori lama yang sudah dihapus dari master tetap bisa dipilih
        lama?.kategori?.let { if (it !in pilihan) pilihan.add(it) }

        if (pilihan.isEmpty()) {
            Toast.makeText(this, "Tambahkan kategori Expense dulu", Toast.LENGTH_SHORT).show()
            return
        }

        val view: View = layoutInflater.inflate(R.layout.dialog_expense, null)
        val etNama = view.findViewById<EditText>(R.id.etNamaExpense)
        val etJumlah = view.findViewById<EditText>(R.id.etJumlahExpense)
        val etDeskripsi = view.findViewById<EditText>(R.id.etDeskripsiExpense)

        val spnKategori = view.findViewById<Spinner>(R.id.spnKategoriExpense)
        spnKategori.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, pilihan)

        if (lama != null) {
            etNama.setText(lama.nama)
            etJumlah.setText(lama.jumlah.toString())
            etDeskripsi.setText(lama.deskripsi)
            lama.kategori?.let { spnKategori.setSelection(pilihan.indexOf(it)) }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (lama == null) "Tambah Expense" else "Ubah Expense")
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
                    semuaExpense.add(
                        dcExpense(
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
                Toast.makeText(this, "Expense disimpan", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun konfirmasiHapus(item: dcExpense) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus Data")
            .setMessage("Apakah Anda yakin ingin menghapus ${item.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                semuaExpense.removeAll { it.id == item.id }
                simpanKeSP()
                perbaruiTampilan()
                Toast.makeText(this, "${item.nama} berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}