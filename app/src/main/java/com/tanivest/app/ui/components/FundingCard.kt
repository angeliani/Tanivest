package com.tanivest.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanivest.app.data.model.Funding
import com.tanivest.app.ui.theme.*

/**
 * FundingCard.kt — Kartu UI untuk satu proyek pendanaan populer.
 * Path: app/src/main/java/com/tanivest/app/ui/components/FundingCard.kt
 *
 * Ditampilkan di LazyRow pada HomeScreen.
 * Kompatibel API 24+.
 */

// ── Warna tambahan khusus untuk FundingCard (APY badge) ─────────────────────
private val ApyBadgeBg    = Color(0xFF3F5E2D)   // GreenPrimary
private val ApyBadgeText  = Color(0xFFFFFFFF)

// ── Ukuran tetap kartu ──────────────────────────────────────────────────────
private val CARD_WIDTH  = 220.dp
private val IMAGE_HEIGHT = 120.dp

/**
 * Kartu pendanaan yang tampil sebagai item di horizontal scroll.
 *
 * @param funding  data proyek yang akan ditampilkan
 * @param onClick  callback saat kartu ditekan
 */
@Composable
fun FundingCard(
    funding: Funding,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TanivestClickableCard(
        onClick      = onClick,
        modifier     = modifier.width(CARD_WIDTH),
        cornerRadius = 16.dp,
        elevation    = 3.dp
    ) {
        Column {
            // ── Gambar + APY Badge ────────────────────────────────────────
            FundingCardImage(
                apyPercentage = funding.apyPercentage
            )

            // ── Konten teks ───────────────────────────────────────────────
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // Judul + Rating
                FundingCardTitle(
                    title  = funding.title,
                    rating = funding.rating
                )

                Spacer(Modifier.height(2.dp))

                // Lokasi
                Text(
                    text       = funding.location,
                    fontFamily = Poppins,
                    fontSize   = 11.sp,
                    color      = TextSecondary,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(10.dp))

                // Harga per lot
                Text(
                    text       = funding.formattedPricePerLot,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp,
                    color      = GreenSecondary
                )
                Text(
                    text       = "per lot",
                    fontFamily = Poppins,
                    fontSize   = 10.sp,
                    color      = TextSecondary
                )

                Spacer(Modifier.height(10.dp))

                // Pengawas / Supervisor row
                FundingCardSupervisorRow(
                    supervisorName = funding.supervisorName,
                    supervisorRole = funding.supervisorRole
                )

                Spacer(Modifier.height(10.dp))

                // Progress lot
                FundingCardProgress(
                    lotsSold    = funding.lotsSold,
                    totalLots   = funding.totalLots,
                    soldFraction = funding.soldFraction
                )
            }
        }
    }
}

// ── Sub-composable: Gambar dengan APY badge ──────────────────────────────────
@Composable
private fun FundingCardImage(
    apyPercentage: Double
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IMAGE_HEIGHT)
            .background(GreenSurface)   // placeholder — tidak perlu Coil agar API24 aman
    ) {
        // Placeholder ikon daun di tengah
        Box(
            modifier          = Modifier.fillMaxSize(),
            contentAlignment  = Alignment.Center
        ) {
            Text(
                text     = "🌾",
                fontSize = 40.sp
            )
        }

        // APY Badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            shape  = RoundedCornerShape(8.dp),
            color  = ApyBadgeBg
        ) {
            Text(
                text       = "${apyPercentage.toInt()}% APY",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 11.sp,
                color      = ApyBadgeText,
                modifier   = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

// ── Sub-composable: Judul + bintang rating ───────────────────────────────────
@Composable
private fun FundingCardTitle(
    title: String,
    rating: Double
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text       = title,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize   = 13.sp,
            color      = TextPrimary,
            maxLines   = 1,
            overflow   = TextOverflow.Ellipsis,
            modifier   = Modifier.weight(1f)
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector        = Icons.Filled.Star,
            contentDescription = null,
            tint               = Color(0xFFFBBF24),   // amber-400 — tidak butuh API baru
            modifier           = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(2.dp))
        Text(
            text       = String.format("%.1f", rating),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize   = 11.sp,
            color      = TextSecondary
        )
    }
}

// ── Sub-composable: Baris supervisor ────────────────────────────────────────
@Composable
private fun FundingCardSupervisorRow(
    supervisorName: String,
    supervisorRole: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier          = Modifier
            .fillMaxWidth()
            .background(SurfaceVariant, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        // Avatar placeholder
        Box(
            modifier          = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(GreenMint),
            contentAlignment  = Alignment.Center
        ) {
            Text(
                text     = supervisorName.take(1).uppercase(),
                fontSize = 12.sp,
                color    = GreenPrimary,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text       = supervisorName,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 11.sp,
                color      = TextPrimary,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis
            )
            Text(
                text       = supervisorRole,
                fontFamily = Poppins,
                fontSize   = 9.sp,
                color      = TextSecondary
            )
        }
    }
}

// ── Sub-composable: Progress bar lot terjual ─────────────────────────────────
@Composable
private fun FundingCardProgress(
    lotsSold: Int,
    totalLots: Int,
    soldFraction: Float
) {
    Column {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text       = "Terkumpul",
                fontFamily = Poppins,
                fontSize   = 10.sp,
                color      = TextSecondary
            )
            Text(
                text       = "$lotsSold / $totalLots lot",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 10.sp,
                color      = GreenSecondary
            )
        }
        Spacer(Modifier.height(4.dp))
        // LinearProgressIndicator kompatibel API 24
        LinearProgressIndicator(
            progress            = soldFraction.coerceIn(0f, 1f),
            modifier            = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color               = GreenSecondary,
            trackColor          = GreenSurface
        )
    }
}
