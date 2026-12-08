package kelas.paba.dompetku

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterTransaksi(
    private var data: List<dcTransaksi>,
    private val onSync: (dcTransaksi) -> Unit,
    private val onUbah: (dcTransaksi) -> Unit,
    private val onHapus: (dcTransaksi) -> Unit
) : RecyclerView.Adapter<AdapterTransaksi.ViewHolder>() {

    private var peta: Map<String, String> = emptyMap()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nama: TextView = view.findViewById(R.id.tvNamaTransaksi)
        val jumlah: TextView = view.findViewById(R.id.tvJumlahTransaksi)
        val info: TextView = view.findViewById(R.id.tvInfoTransaksi)
        val status: TextView = view.findViewById(R.id.tvStatusSync)
        val deskripsi: TextView = view.findViewById(R.id.tvDeskripsiTransaksi)
        val btnSync: Button = view.findViewById(R.id.btnSyncTransaksi)
        val btnUbah: Button = view.findViewById(R.id.btnUbahTransaksi)
        val btnHapus: Button = view.findViewById(R.id.btnHapusTransaksi)
    }

    fun perbarui(dataBaru: List<dcTransaksi>, petaBaru: Map<String, String>) {
        data = dataBaru
        peta = petaBaru
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.transaksi_recycle, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]
        val income = item.tipe == KategoriStore.INCOME
        val sudahSync = CloudStore.sudahSync(item, peta)

        holder.nama.text = item.nama
        holder.jumlah.text = (if (income) "+ " else "- ") + DataStore.rupiah(item.jumlah)
        holder.jumlah.setTextColor(Color.parseColor(if (income) "#2E7D32" else "#C62828"))
        holder.info.text = "${item.kategori ?: "-"} • ${item.tanggal} • ${item.tipe}"

        holder.status.text = if (sudahSync) "Sudah sync" else "Belum sync"
        holder.status.setTextColor(Color.parseColor(if (sudahSync) "#2E7D32" else "#EF6C00"))
        holder.btnSync.isEnabled = !sudahSync

        holder.deskripsi.text = item.deskripsi
        holder.deskripsi.visibility =
            if (item.deskripsi.isNullOrBlank()) View.GONE else View.VISIBLE

        holder.itemView.setOnClickListener { onUbah(item) }
        holder.btnSync.setOnClickListener { onSync(item) }
        holder.btnUbah.setOnClickListener { onUbah(item) }
        holder.btnHapus.setOnClickListener { onHapus(item) }
    }

    override fun getItemCount(): Int = data.size
}