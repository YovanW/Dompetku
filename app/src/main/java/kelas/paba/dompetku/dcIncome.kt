package kelas.paba.dompetku

data class dcIncome(
    val id: Long,
    var nama: String,
    var jumlah: Long,
    var deskripsi: String,
    val tanggal: String,          // format yyyy-MM-dd
    var kategori: String? = null  // nullable: data lama belum punya kategori
)