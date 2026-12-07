package kelas.paba.dompetku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class AdapterIncome(
    private val data: List<dcIncome>,
    private val onUbah: (dcIncome) -> Unit,
    private val onHapus: (dcIncome) -> Unit
) : RecyclerView.Adapter<AdapterIncome.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nama: TextView = view.findViewById(R.id.namaIncome)
        val jumlah: TextView = view.findViewById(R.id.jumlahIncome)
        val deskripsi: TextView = view.findViewById(R.id.deskripsiIncome)
        val btnUbah: Button = view.findViewById(R.id.btnUbahIncome)
        val btnHapus: Button = view.findViewById(R.id.btnHapusIncome)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.income_recycle, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]
        val rupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        holder.nama.text = item.nama
        holder.jumlah.text = rupiah.format(item.jumlah)
        holder.deskripsi.text = item.deskripsi

        // tekan item untuk mengubah
        holder.itemView.setOnClickListener { onUbah(item) }
        holder.btnUbah.setOnClickListener { onUbah(item) }
        holder.btnHapus.setOnClickListener { onHapus(item) }
    }

    override fun getItemCount(): Int = data.size
}