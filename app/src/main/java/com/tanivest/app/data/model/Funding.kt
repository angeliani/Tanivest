package com.tanivest.app.data.model

/**
 * Funding.kt — Data model untuk proyek pendanaan pertanian.
 * Path: app/src/main/java/com/tanivest/app/data/model/Funding.kt
 *
 * Kompatibel API 24+. Tidak menggunakan API baru.
 */
data class Funding(
    val id: String,
    val title: String,
    val location: String,
    val category: String,          // "Pertanian", "Perkebunan", dll.
    val imageUrl: String,
    val pricePerLot: Long,         // harga per lot dalam Rupiah
    val totalLots: Int,            // total lot tersedia
    val lotsSold: Int,             // lot yang sudah terjual
    val roiPerYear: Double,        // estimasi ROI per tahun (%)
    val apyPercentage: Double,     // APY (%)
    val rating: Double,            // rating bintang
    val supervisorName: String,
    val supervisorImageUrl: String,
    val supervisorRole: String,    // "Mentor", "Pengawas Proyek", dll.
    val description: String,
    val landArea: String,          // "8 Hektar"
    val address: String,
    val status: String = "active"  // "active" | "completed" | "full"
) {
    /** Persentase lot yang sudah terjual (0.0 – 1.0) */
    val soldFraction: Float
        get() = if (totalLots == 0) 0f else (lotsSold.toFloat() / totalLots.toFloat())

    /** Lot yang masih tersedia */
    val lotsAvailable: Int
        get() = totalLots - lotsSold

    /** Total nilai pendanaan (Rupiah) */
    val totalFundingValue: Long
        get() = pricePerLot * totalLots

    /** Format harga per lot ke string "Rp500.000" */
    val formattedPricePerLot: String
        get() = formatRupiah(pricePerLot)

    companion object {
        fun formatRupiah(amount: Long): String {
            val str = amount.toString()
            val result = StringBuilder()
            var count = 0
            for (i in str.indices.reversed()) {
                if (count > 0 && count % 3 == 0) result.insert(0, '.')
                result.insert(0, str[i])
                count++
            }
            return "Rp$result"
        }
    }
}
