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
    private lateinit var spnSync: Spinner
    private lateinit var spnKategori: Spinner
    private lateinit var tvKosong: TextView
    private lateinit var tvInfoSync: TextView
    private lateinit var btnSyncSemua: Button
    private lateinit var btnAmbilCloud: Button

    private var semua: List<dcTransaksi> = emptyList()
    private var peta: Map<String, String> = emptyMap()

    private val semuaKategori = "Semua kategori"
    private val opsiFilter = listOf("Semua", KategoriStore.INCOME, KategoriStore.EXPENSE)
    private val opsiUrut = listOf("Terbaru", "Terlama", "Jumlah terbesar", "Jumlah terkecil")
    private val opsiSync = listOf("Semua status", "Sudah sync", "Belum sync")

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
        spnSync = findViewById(R.id.spnSync)
        spnKategori = findViewById(R.id.spnKategori)
        tvKosong = findViewById(R.id.tvKosong)
        tvInfoSync = findViewById(R.id.tvInfoSync)
        btnSyncSemua = findViewById(R.id.btnSyncSemua)
        btnAmbilCloud = findViewById(R.id.btnAmbilCloud)

        adapter = AdapterTransaksi(
            emptyList(),
            onSync = { sinkronSatu(it) },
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
        spnSync.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opsiSync)
        spnKategori.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf(semuaKategori))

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
        spnSync.onItemSelectedListener = pemicu
        spnKategori.onItemSelectedListener = pemicu

        etCari.doAfterTextChanged { terapkan() }

        btnSyncSemua.setOnClickListener { sinkronSemua() }
        btnAmbilCloud.setOnClickListener { ambilDariCloud() }
    }

    override fun onResume() {
        super.onResume()
        muatUlang()
    }

    private fun muatUlang() {
        semua = DataStore.semuaTransaksi(this)
        peta = CloudStore.muatPeta(this)
        perbaruiDaftarKategori()
        terapkan()
    }

    // pilihan kategori mengikuti data yang ada, pilihan sebelumnya dipertahankan
    private fun perbaruiDaftarKategori() {
        val dipilih = spnKategori.selectedItem?.toString()
        val daftar = listOf(semuaKategori) +
                semua.mapNotNull { it.kategori }.filter { it.isNotBlank() }.distinct().sorted()
        spnKategori.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftar)
        val indeks = daftar.indexOf(dipilih)
        spnKategori.setSelection(if (indeks >= 0) indeks else 0)
    }

    private fun terapkan() {
        val kataKunci = etCari.text.toString().trim()
        val filterTipe = spnFilter.selectedItem.toString()
        val filterSync = spnSync.selectedItemPosition   // 0 semua, 1 sudah, 2 belum
        val filterKategori = spnKategori.selectedItem?.toString() ?: semuaKategori

        val tersaring = semua.filter { t ->
            (filterTipe == "Semua" || t.tipe == filterTipe) &&
                    (filterSync == 0 || (filterSync == 1) == CloudStore.sudahSync(t, peta)) &&
                    (filterKategori == semuaKategori || t.kategori == filterKategori) &&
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

        adapter.perbarui(hasil, peta)
        tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE

        val belum = CloudStore.jumlahBelumSync(semua, peta)
        tvInfoSync.text =
            if (belum == 0) "Semua data sudah ter-sync" else "$belum perubahan belum ter-sync"
    }

    // ---------- Sync ----------

    private fun sibuk(nilai: Boolean) {
        btnSyncSemua.isEnabled = !nilai
        btnAmbilCloud.isEnabled = !nilai
        if (nilai) tvInfoSync.text = "Memproses..."
    }

    private fun punyaKoneksi(): Boolean {
        if (CloudStore.adaInternet(this)) return true
        Toast.makeText(this, "Tidak ada koneksi internet", Toast.LENGTH_SHORT).show()
        return false
    }

    private fun selesaiSync(pesan: String) {
        sibuk(false)
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
        muatUlang()
    }

    private fun sinkronSatu(item: dcTransaksi) {
        if (!punyaKoneksi()) return
        sibuk(true)
        CloudStore.sinkronSatu(this, item) { _, pesan -> selesaiSync(pesan) }
    }

    private fun sinkronSemua() {
        if (!punyaKoneksi()) return
        sibuk(true)
        CloudStore.sinkronSemua(this) { _, pesan -> selesaiSync(pesan) }
    }

    private fun ambilDariCloud() {
        if (!punyaKoneksi()) return
        sibuk(true)
        CloudStore.ambilDariCloud(this) { _, pesan -> selesaiSync(pesan) }
    }

    // ---------- Ubah dan hapus ----------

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
                muatUlang()
                Toast.makeText(this, "${item.nama} berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}