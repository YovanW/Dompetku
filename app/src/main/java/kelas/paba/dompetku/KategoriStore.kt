package kelas.paba.dompetku

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// satu tempat untuk baca dan simpan kategori (JSON di SharedPreferences)
object KategoriStore {
    const val INCOME = "Income"
    const val EXPENSE = "Expense"

    private fun sp(context: Context) =
        context.getSharedPreferences("dataDompetku", Context.MODE_PRIVATE)

    fun muat(context: Context): ArrayList<dcKategori> {
        val json = sp(context).getString("spKategori", null)
            ?: return dataAwal().also { simpan(context, it) }
        val type = object : TypeToken<ArrayList<dcKategori>>() {}.type
        return Gson().fromJson(json, type)
    }

    fun simpan(context: Context, data: List<dcKategori>) {
        sp(context).edit().putString("spKategori", Gson().toJson(data)).apply()
    }

    fun namaUntuk(context: Context, tipe: String): List<String> =
        muat(context).filter { it.tipe == tipe }.map { it.nama }

    // hanya dipakai saat pertama kali, ketika belum ada data
    private fun dataAwal() = arrayListOf(
        dcKategori(1, "Gaji", INCOME),
        dcKategori(2, "Bonus", INCOME),
        dcKategori(3, "Lainnya", INCOME),
        dcKategori(4, "Makanan", EXPENSE),
        dcKategori(5, "Transportasi", EXPENSE),
        dcKategori(6, "Tagihan", EXPENSE),
        dcKategori(7, "Lainnya", EXPENSE)
    )
}