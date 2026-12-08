package kelas.paba.dompetku

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.WriteBatch
import com.google.firebase.firestore.firestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object CloudStore {
    private const val KEY_TANDA = "spSyncTanda"
    private val gson = Gson()

    private fun sp(context: Context) =
        context.getSharedPreferences("dataDompetku", Context.MODE_PRIVATE)

    private fun koleksi(): CollectionReference? {
        val uid = Firebase.auth.currentUser?.uid ?: return null
        return Firebase.firestore.collection("users").document(uid).collection("transaksi")
    }

    fun kunci(tipe: String, id: Long) = "${tipe}_$id"

    // isi data saat terakhir di-sync, dipakai untuk mendeteksi perubahan
    fun tanda(t: dcTransaksi) =
        "${t.nama}|${t.jumlah}|${t.deskripsi ?: ""}|${t.tanggal}|${t.kategori ?: ""}"

    fun muatPeta(context: Context): HashMap<String, String> {
        val json = sp(context).getString(KEY_TANDA, null) ?: return HashMap()
        val type = object : TypeToken<HashMap<String, String>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun simpanPeta(context: Context, peta: Map<String, String>) {
        sp(context).edit().putString(KEY_TANDA, gson.toJson(peta)).apply()
    }

    fun sudahSync(t: dcTransaksi, peta: Map<String, String>) =
        peta[kunci(t.tipe, t.id)] == tanda(t)

    // data baru atau berubah + data yang sudah dihapus lokal tapi masih ada di cloud
    fun jumlahBelumSync(semua: List<dcTransaksi>, peta: Map<String, String>): Int {
        val belumUnggah = semua.count { !sudahSync(it, peta) }
        val adaLokal = semua.map { kunci(it.tipe, it.id) }.toSet()
        val belumHapus = peta.keys.count { it !in adaLokal }
        return belumUnggah + belumHapus
    }

    fun jumlahBelumSync(context: Context): Int =
        jumlahBelumSync(DataStore.semuaTransaksi(context), muatPeta(context))

    fun adaInternet(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun dokumen(t: dcTransaksi) = hashMapOf<String, Any>(
        "id" to t.id,
        "tipe" to t.tipe,
        "nama" to t.nama,
        "jumlah" to t.jumlah,
        "deskripsi" to (t.deskripsi ?: ""),
        "tanggal" to t.tanggal,
        "kategori" to (t.kategori ?: ""),
        "diubah" to FieldValue.serverTimestamp()
    )

    // Sync satu data (create / update)
    fun sinkronSatu(context: Context, t: dcTransaksi, selesai: (Boolean, String) -> Unit) {
        val app = context.applicationContext
        val ref = koleksi() ?: return selesai(false, "Belum login")

        ref.document(kunci(t.tipe, t.id)).set(dokumen(t))
            .addOnSuccessListener {
                val peta = muatPeta(app)
                peta[kunci(t.tipe, t.id)] = tanda(t)
                simpanPeta(app, peta)
                selesai(true, "${t.nama} berhasil di-sync")
            }
            .addOnFailureListener { selesai(false, "Sync gagal: ${it.message}") }
    }

    // Sync keseluruhan data: unggah yang baru/berubah, hapus yang sudah dihapus lokal
    fun sinkronSemua(context: Context, selesai: (Boolean, String) -> Unit) {
        val app = context.applicationContext
        val ref = koleksi() ?: return selesai(false, "Belum login")

        val semua = DataStore.semuaTransaksi(app)
        val peta = muatPeta(app)
        val unggah = semua.filter { !sudahSync(it, peta) }
        val adaLokal = semua.map { kunci(it.tipe, it.id) }.toSet()
        val hapus = peta.keys.filter { it !in adaLokal }

        if (unggah.isEmpty() && hapus.isEmpty()) {
            return selesai(true, "Semua data sudah ter-sync")
        }

        val operasi = ArrayList<(WriteBatch) -> Unit>()
        unggah.forEach { t ->
            operasi.add { it.set(ref.document(kunci(t.tipe, t.id)), dokumen(t)) }
        }
        hapus.forEach { k ->
            operasi.add { it.delete(ref.document(k)) }
        }

        // satu batch maksimal 500 operasi
        val tugas = operasi.chunked(400).map { potongan ->
            val batch = Firebase.firestore.batch()
            potongan.forEach { it(batch) }
            batch.commit()
        }

        Tasks.whenAll(tugas)
            .addOnSuccessListener {
                val terbaru = muatPeta(app)
                unggah.forEach { terbaru[kunci(it.tipe, it.id)] = tanda(it) }
                hapus.forEach { terbaru.remove(it) }
                simpanPeta(app, terbaru)
                selesai(true, "Sync selesai: ${unggah.size} diunggah, ${hapus.size} dihapus")
            }
            .addOnFailureListener { selesai(false, "Sync gagal: ${it.message}") }
    }

    // Ambil data dari cloud ke perangkat (read)
    fun ambilDariCloud(context: Context, selesai: (Boolean, String) -> Unit) {
        val app = context.applicationContext
        val ref = koleksi() ?: return selesai(false, "Belum login")

        ref.get()
            .addOnSuccessListener { hasil ->
                val income = DataStore.muatIncome(app)
                val expense = DataStore.muatExpense(app)
                val peta = muatPeta(app)
                val lokalMap = DataStore.semuaTransaksi(app).associateBy { kunci(it.tipe, it.id) }
                var baru = 0
                var diperbarui = 0

                for (doc in hasil) {
                    val tipe = doc.getString("tipe") ?: continue
                    if (tipe != KategoriStore.INCOME && tipe != KategoriStore.EXPENSE) continue
                    val id = doc.getLong("id") ?: continue
                    val nama = doc.getString("nama") ?: continue
                    val jumlah = doc.getLong("jumlah") ?: continue
                    val tanggal = doc.getString("tanggal") ?: continue
                    val deskripsi = doc.getString("deskripsi") ?: ""
                    val kategori = doc.getString("kategori") ?: ""

                    val dariCloud = dcTransaksi(id, tipe, nama, jumlah, deskripsi, tanggal, kategori)
                    val k = kunci(tipe, id)
                    val lokal = lokalMap[k]

                    // dihapus di perangkat ini, menunggu Sync Semua
                    if (lokal == null && k in peta) continue
                    // ada perubahan lokal yang belum di-sync, data lokal diutamakan
                    if (lokal != null && peta[k] != tanda(lokal)) continue

                    if (lokal == null) baru++
                    else if (tanda(lokal) != tanda(dariCloud)) diperbarui++

                    if (tipe == KategoriStore.INCOME) {
                        val item = dcIncome(id, nama, jumlah, deskripsi, tanggal, kategori)
                        val i = income.indexOfFirst { it.id == id }
                        if (i >= 0) income[i] = item else income.add(item)
                    } else {
                        val item = dcExpense(id, nama, jumlah, deskripsi, tanggal, kategori)
                        val i = expense.indexOfFirst { it.id == id }
                        if (i >= 0) expense[i] = item else expense.add(item)
                    }
                    peta[k] = tanda(dariCloud)
                }

                DataStore.simpanIncome(app, income)
                DataStore.simpanExpense(app, expense)
                simpanPeta(app, peta)
                selesai(true, "Selesai: $baru data baru, $diperbarui diperbarui")
            }
            .addOnFailureListener { selesai(false, "Gagal mengambil data: ${it.message}") }
    }

    // dipanggil saat logout supaya akun lain tidak melihat data ini
    fun bersihkanLokal(context: Context) {
        sp(context).edit()
            .remove("spIncome")
            .remove("spExpense")
            .remove(KEY_TANDA)
            .apply()
    }
}