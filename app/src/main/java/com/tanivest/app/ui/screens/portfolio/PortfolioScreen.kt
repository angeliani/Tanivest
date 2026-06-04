package com.tanivest.app.ui.screens.portfolio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tanivest.app.data.local.PortfolioEntity
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.ui.navigation.TanivestBottomNavBar
import com.tanivest.app.ui.theme.*

@Composable
fun PortfolioScreen(
    navController: NavController,
    viewModel: PortfolioViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadPortfolio()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = OffWhite,
        topBar = {
            Row(
                modifier              = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    "Portofolio Saya",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 20.sp,
                    color      = TextPrimary
                )
                IconButton(onClick = viewModel::refresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = GreenPrimary)
                }
            }
        },
        bottomBar = { TanivestBottomNavBar(navController = navController) }
    ) { innerPadding ->
        when (val state = uiState) {
            is PortfolioViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            }
            is PortfolioViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text("⚠️", fontSize = 40.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(state.message, fontFamily = Poppins, color = TextSecondary, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = viewModel::refresh,
                            colors  = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                        ) {
                            Text("Coba Lagi", fontFamily = Poppins)
                        }
                    }
                }
            }
            is PortfolioViewModel.UiState.Success -> {
                LazyColumn(
                    contentPadding      = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier            = Modifier.padding(innerPadding)
                ) {
                    // Summary card
                    item {
                        PortfolioSummaryCard(
                            currentBalance  = state.currentBalance,
                            totalInvestment = state.totalInvestment,
                            projectCount    = state.portfolios.size
                        )
                    }

                    if (state.totalInvestment > 0L) {
                        item {
                            PortfolioDonutChart(
                                currentBalance  = state.currentBalance,
                                totalInvestment = state.totalInvestment
                            )
                        }
                    }

                    // Header list investasi aktif
                    if (state.portfolios.isNotEmpty()) {
                        item {
                            Text(
                                "Investasi Aktif (${state.portfolios.size})",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 15.sp,
                                color      = TextPrimary,
                                modifier   = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                        items(items = state.portfolios, key = { it.id }) { portfolio ->
                            PortfolioItemCard(
                                portfolio = portfolio,
                                modifier  = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        item {
                            Box(
                                modifier         = Modifier.fillMaxWidth().padding(top = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🌱", fontSize = 56.sp)
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        "Belum ada investasi",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize   = 16.sp,
                                        color      = TextPrimary
                                    )
                                    Text(
                                        "Mulai invest dan pantau hasilnya di sini",
                                        fontFamily = Poppins,
                                        fontSize   = 13.sp,
                                        color      = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortfolioDonutChart(
    currentBalance: Long,
    totalInvestment: Long
) {
    val total = currentBalance + totalInvestment
    if (total <= 0L) return

    val balanceRatio    = currentBalance.toFloat() / total.toFloat()
    val investRatio     = totalInvestment.toFloat() / total.toFloat()
    val colorBalance    = GreenPrimary
    val colorInvestment = Color(0xFF8BC34A)
    val colorEmpty      = Color(0xFFE8F5E9)

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier            = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Distribusi Aset",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 15.sp,
                color      = TextPrimary,
                modifier   = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Donut Canvas
                Box(
                    modifier         = Modifier.size(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(140.dp)) {
                        val strokeWidth = 28.dp.toPx()
                        val radius      = (size.minDimension - strokeWidth) / 2f
                        val topLeft     = Offset(
                            x = center.x - radius,
                            y = center.y - radius
                        )
                        val arcSize = Size(radius * 2f, radius * 2f)

                        // Background arc (empty)
                        drawArc(
                            color       = colorEmpty,
                            startAngle  = -90f,
                            sweepAngle  = 360f,
                            useCenter   = false,
                            topLeft     = topLeft,
                            size        = arcSize,
                            style       = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )

                        // Saldo aktif arc
                        if (balanceRatio > 0f) {
                            drawArc(
                                color      = colorBalance,
                                startAngle = -90f,
                                sweepAngle = 360f * balanceRatio,
                                useCenter  = false,
                                topLeft    = topLeft,
                                size       = arcSize,
                                style      = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                        }

                        // Total investasi arc
                        if (investRatio > 0f) {
                            drawArc(
                                color      = colorInvestment,
                                startAngle = -90f + 360f * balanceRatio,
                                sweepAngle = 360f * investRatio,
                                useCenter  = false,
                                topLeft    = topLeft,
                                size       = arcSize,
                                style      = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                        }
                    }

                    // Teks di tengah
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "Total",
                            fontFamily = Poppins,
                            fontSize   = 10.sp,
                            color      = TextSecondary
                        )
                        Text(
                            text       = formatRupiahShort(total),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 13.sp,
                            color      = TextPrimary
                        )
                    }
                }

                Spacer(Modifier.width(20.dp))

                // Legend
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DonutLegendItem(
                        color   = colorBalance,
                        label   = "Saldo Aktif",
                        amount  = currentBalance,
                        percent = balanceRatio * 100f
                    )
                    DonutLegendItem(
                        color   = colorInvestment,
                        label   = "Total Investasi",
                        amount  = totalInvestment,
                        percent = investRatio * 100f
                    )
                }
            }
        }
    }
}

@Composable
private fun DonutLegendItem(color: Color, label: String, amount: Long, percent: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text       = label,
                fontFamily = Poppins,
                fontSize   = 11.sp,
                color      = TextSecondary
            )
            Text(
                text       = "${FundingResponse.formatRupiah(amount)} · ${"%.1f".format(percent)}%",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 12.sp,
                color      = TextPrimary
            )
        }
    }
}

// Summary card
@Composable
private fun PortfolioSummaryCard(
    currentBalance: Long,
    totalInvestment: Long,
    projectCount: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .background(Brush.linearGradient(listOf(GreenPrimary, GreenSecondary)), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Column {
            Text(
                "Ringkasan Portofolio",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 14.sp,
                color      = Color.White.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Saldo Aktif", fontFamily = Poppins, fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                    Spacer(Modifier.height(4.dp))
                    // Fix #5: Nilai saldo dan investasi diambil dari state yang sudah benar
                    Text(
                        FundingResponse.formatRupiah(currentBalance),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 18.sp,
                        color      = Color.White
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total Investasi", fontFamily = Poppins, fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        FundingResponse.formatRupiah(totalInvestment),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 18.sp,
                        color      = Color.White
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Divider(color = Color.White.copy(alpha = 0.2f))
            Spacer(Modifier.height(12.dp))
            Text(
                "$projectCount proyek aktif",
                fontFamily = Poppins,
                fontSize   = 12.sp,
                color      = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun PortfolioItemCard(portfolio: PortfolioEntity, modifier: Modifier = Modifier) {
    Card(
        modifier  = modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier         = Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)).background(GreenSurface),
                contentAlignment = Alignment.Center
            ) {
                Text("🌾", fontSize = 24.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (portfolio.projectCategory.isNotEmpty()) {
                    Surface(shape = RoundedCornerShape(4.dp), color = GreenMint) {
                        Text(
                            text       = portfolio.projectCategory,
                            fontFamily = Poppins,
                            fontSize   = 9.sp,
                            color      = GreenPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    portfolio.projectTitle.ifEmpty { "Proyek #${portfolio.projectId}" },
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp,
                    color      = TextPrimary
                )
                Text(
                    portfolio.projectLocation.ifEmpty { "Lokasi tidak tersedia" },
                    fontFamily = Poppins,
                    fontSize   = 11.sp,
                    color      = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text("Lot dimiliki", fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
                        Text("${portfolio.lotsOwned} lot", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GreenPrimary)
                    }
                    Column {
                        Text("Total Investasi", fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
                        Text(
                            FundingResponse.formatRupiah(portfolio.totalInvestment),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 13.sp,
                            color      = GreenSecondary
                        )
                    }
                }
                if (portfolio.roiPercentage > 0f) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "ROI ${"%.1f".format(portfolio.roiPercentage)}% · Tenor ${portfolio.tenorMonths} bulan",
                        fontFamily = Poppins,
                        fontSize   = 10.sp,
                        color      = TextSecondary
                    )
                }
            }
        }
    }
}

private fun formatRupiahShort(amount: Long): String {
    return when {
        amount >= 1_000_000L -> "Rp${"%.1f".format(amount / 1_000_000.0)}jt"
        amount >= 1_000L     -> "Rp${"%.0f".format(amount / 1_000.0)}rb"
        else                 -> "Rp$amount"
    }
}