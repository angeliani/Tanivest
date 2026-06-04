package com.tanivest.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FundingResponse(
    @SerialName("id") val id: Long = 0L,
    @SerialName("title") val title: String = "",
    @SerialName("category") val category: String = "",
    @SerialName("location") val location: String = "",
    @SerialName("price_per_lot") val pricePerLot: Long = 0L,
    @SerialName("roi_percentage") val roiPercentage: Float = 0f,
    @SerialName("tenor_months") val tenorMonths: Int = 0,
    @SerialName("total_lots") val totalLots: Int = 0,
    @SerialName("sold_lots") val soldLots: Int = 0,
    @SerialName("mentor_name") val mentorName: String = ""
) {
    val soldFraction: Float
        get() = if (totalLots == 0) 0f else soldLots.toFloat() / totalLots.toFloat()

    val lotsAvailable: Int
        get() = totalLots - soldLots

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
