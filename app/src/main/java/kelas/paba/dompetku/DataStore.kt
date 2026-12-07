package kelas.paba.dompetku

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.NumberFormat
import java.util.Locale

object DataStore {
    private val gson = Gson()

    private fun sp(context: Context) =
        context.getSharedPreferences("dataDompetku", Context.MODE_PRIVATE)

    fun muatIncome(context: Context): ArrayList<dcIncome> {
        val json = sp(context).getString("spIncome", null) ?: return ArrayList()
        val type = object : TypeToken<ArrayList<dcIncome>>() {}.type
        return gson.fromJson(json, type)
    }

    fun muatExpense(context: Context): ArrayList<dcExpense> {
        val json = sp(context).getString("spExpense", null) ?: return ArrayList()
        val type = object : TypeToken<ArrayList<dcExpense>>() {}.type
        return gson.fromJson(json, type)
    }

    fun simpanIncome(context: Context, data: List<dcIncome>) {
        sp(context).edit().putString("spIncome", gson.toJson(data)).apply()
    }

    fun simpanExpense(context: Context, data: List<dcExpense>) {
        sp(context).edit().putString("spExpense", gson.toJson(data)).apply()
    }

    fun totalIncome(context: Context): Long = muatIncome(context).sumOf { it.jumlah }

    fun totalExpense(context: Context): Long = muatExpense(context).sumOf { it.jumlah }

    // satu-satunya tempat income dan expense diubah menjadi dcTransaksi
    fun semuaTransaksi(context: Context): List<dcTransaksi> {
        val income = muatIncome(context).map {
            dcTransaksi(it.id, KategoriStore.INCOME, it.nama, it.jumlah, it.deskripsi, it.tanggal, it.kategori)
        }
        val expense = muatExpense(context).map {
            dcTransaksi(it.id, KategoriStore.EXPENSE, it.nama, it.jumlah, it.deskripsi, it.tanggal, it.kategori)
        }
        return income + expense
    }

    fun rupiah(nilai: Long): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        format.maximumFractionDigits = 0
        return format.format(nilai)
    }
}