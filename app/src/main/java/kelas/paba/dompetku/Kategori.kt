package kelas.paba.dompetku

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Kategori : AppCompatActivity() {
    private val semuaKategori = ArrayList<dcKategori>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_kategori)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        semuaKategori.addAll(KategoriStore.muat(this))

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, ArrayList<String>())
        val lvKategori = findViewById<ListView>(R.id.lvKategori)
        lvKategori.adapter = adapter
        perbaruiTampilan()

        // tekan = ubah, tekan lama = hapus
        lvKategori.setOnItemClickListener { _, _, position, _ ->
            tampilkanForm(semuaKategori[position])
        }
        lvKategori.setOnItemLongClickListener { _, _, position, _ ->
            konfirmasiHapus(semuaKategori[position])
            true
        }

        findViewById<Button>(R.id.btnTambahKategori).setOnClickListener { tampilkanForm(null) }
        findViewById<Button>(R.id.btnKembaliKategori).setOnClickListener { finish() }
    }

    private fun perbaruiTampilan() {
        adapter.clear()
        adapter.addAll(semuaKategori.map { "${it.nama} (${it.tipe})" })
    }

    private fun simpan() {
        KategoriStore.simpan(this, semuaKategori)
        perbaruiTampilan()
    }

    private fun tampilkanForm(lama: dcKategori?) {
        val view: View = layoutInflater.inflate(R.layout.dialog_kategori, null)
        val etNama = view.findViewById<EditText>(R.id.etNamaKategori)
        val spnTipe = view.findViewById<Spinner>(R.id.spnTipeKategori)

        val tipe = listOf(KategoriStore.INCOME, KategoriStore.EXPENSE)
        spnTipe.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, tipe)

        if (lama != null) {
            etNama.setText(lama.nama)
            spnTipe.setSelection(tipe.indexOf(lama.tipe))
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (lama == null) "Tambah Kategori" else "Ubah Kategori")
            .setView(view)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nama = etNama.text.toString().trim()
                val tipeDipilih = spnTipe.selectedItem.toString()

                if (nama.isEmpty()) {
                    etNama.error = "Nama wajib diisi"
                    return@setOnClickListener
                }
                val sudahAda = semuaKategori.any {
                    it.id != lama?.id && it.tipe == tipeDipilih && it.nama.equals(nama, true)
                }
                if (sudahAda) {
                    etNama.error = "Kategori sudah ada"
                    return@setOnClickListener
                }

                if (lama == null) {
                    semuaKategori.add(dcKategori(System.currentTimeMillis(), nama, tipeDipilih))
                } else {
                    lama.nama = nama
                    lama.tipe = tipeDipilih
                }

                simpan()
                Toast.makeText(this, "Kategori disimpan", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun konfirmasiHapus(item: dcKategori) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kategori")
            .setMessage("Hapus kategori ${item.nama} (${item.tipe})?")
            .setPositiveButton("Hapus") { _, _ ->
                semuaKategori.removeAll { it.id == item.id }
                simpan()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}