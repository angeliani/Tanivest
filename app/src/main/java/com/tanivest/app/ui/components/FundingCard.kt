package com.tanivest.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.ui.theme.*

private val CARD_WIDTH   = 220.dp
private val IMAGE_HEIGHT = 110.dp

@Composable
fun FundingCard(
    funding: FundingResponse,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier  = modifier.width(CARD_WIDTH).clickable(onClick = onClick),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // ── Gambar placeholder + badge ROI
            Box(
                modifier = Modifier.fillMaxWidth().height(IMAGE_HEIGHT).background(GreenSurface)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("🌾", fontSize = 36.sp)
                }
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    shape    = RoundedCornerShape(8.dp),
                    color    = GreenPrimary
                ) {
                    Text(
                        text       = "ROI ${String.format("%.1f", funding.roiPercentage)}%",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 10.sp,
                        color      = Color.White,
                        modifier   = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                // Badge kategori
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                    shape    = RoundedCornerShape(8.dp),
                    color    = GreenMint
                ) {
                    Text(
                        text       = funding.category,
                        fontFamily = Poppins,
                        fontSize   = 9.sp,
                        color      = GreenPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier   = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                // Judul
                Text(
                    text       = funding.title,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp,
                    color      = TextPrimary,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text       = funding.location,
                    fontFamily = Poppins,
                    fontSize   = 11.sp,
                    color      = TextSecondary,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                // Harga
                Text(funding.formattedPricePerLot, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GreenSecondary)
                Text("per lot · Tenor ${funding.tenorMonths} bln", fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                // Mentor row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier          = Modifier.fillMaxWidth().background(SurfaceVariant, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier         = Modifier.size(26.dp).clip(CircleShape).background(GreenMint),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text       = funding.mentorName.take(1).uppercase(),
                            fontSize   = 11.sp,
                            color      = GreenPrimary,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text       = funding.mentorName,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 11.sp,
                        color      = TextPrimary,
                        maxLines   = 1,
                        overflow   = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(8.dp))
                // Progress
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Terkumpul", fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
                    Text("${funding.soldLots}/${funding.totalLots} lot", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, color = GreenSecondary)
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress   = funding.soldFraction.coerceIn(0f, 1f),
                    modifier   = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color      = GreenSecondary,
                    trackColor = GreenSurface
                )
            }
        }
    }
}
