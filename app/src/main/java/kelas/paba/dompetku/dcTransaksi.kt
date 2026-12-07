package kelas.paba.dompetku

data class dcTransaksi(
    val id: Long,
    val tipe: String,        // KategoriStore.INCOME atau KategoriStore.EXPENSE
    val nama: String,
    val jumlah: Long,
    val deskripsi: String?,
    val tanggal: String,
    val kategori: String?
)