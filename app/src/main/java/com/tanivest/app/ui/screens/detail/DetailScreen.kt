package com.tanivest.app.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.ui.navigation.Screen
import com.tanivest.app.ui.theme.*

@Composable
fun DetailScreen(
    navController: NavController,
    projectId: Long,
    viewModel: DetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(projectId) { viewModel.loadProject(projectId) }

    Scaffold(
        containerColor = OffWhite,
        topBar = {
            Row(
                modifier          = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                }
                Text("Detail Proyek", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = TextPrimary)
            }
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is DetailViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            }
            is DetailViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚠️", fontSize = 40.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(state.message, fontFamily = Poppins, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
                        Button(onClick = { viewModel.loadProject(projectId) }, colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)) {
                            Text("Coba Lagi", fontFamily = Poppins)
                        }
                    }
                }
            }
            is DetailViewModel.UiState.Success -> {
                DetailContent(
                    project    = state.project,
                    saldo      = state.saldo,
                    modifier   = Modifier.padding(innerPadding),
                    onBuyClick = {
                        navController.navigate(Screen.Checkout.createRoute(projectId.toString()))
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailContent(
    project: FundingResponse,
    saldo: Long,
    modifier: Modifier = Modifier,
    onBuyClick: () -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            // Hero image
            Box(
                modifier         = Modifier.fillMaxWidth().height(200.dp).background(GreenSurface),
                contentAlignment = Alignment.Center
            ) {
                Text("🌾", fontSize = 72.sp)
                Surface(
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                    shape    = RoundedCornerShape(8.dp),
                    color    = GreenPrimary
                ) {
                    Text(
                        text       = project.category,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 12.sp,
                        color      = White,
                        modifier   = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                Text(project.title, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextPrimary)
                Text(project.location, fontFamily = Poppins, fontSize = 13.sp, color = TextSecondary)

                Spacer(Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(label = "Harga/Lot", value = project.formattedPricePerLot, modifier = Modifier.weight(1f))
                    StatCard(label = "ROI",        value = "${String.format("%.1f", project.roiPercentage)}%", modifier = Modifier.weight(1f))
                    StatCard(label = "Tenor",      value = "${project.tenorMonths} bulan", modifier = Modifier.weight(1f))
                }

                Spacer(Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(label = "Total Lot",   value = "${project.totalLots}", modifier = Modifier.weight(1f))
                    StatCard(label = "Lot Tersisa", value = "${project.lotsAvailable}", modifier = Modifier.weight(1f))
                    StatCard(label = "Terjual",     value = "${project.soldLots}", modifier = Modifier.weight(1f))
                }

                Spacer(Modifier.height(20.dp))

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Progress Pendanaan", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
                        Text("${(project.soldFraction * 100).toInt()}%", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GreenPrimary)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress   = project.soldFraction.coerceIn(0f, 1f),
                        modifier   = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                        color      = GreenSecondary,
                        trackColor = GreenSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("${project.soldLots} dari ${project.totalLots} lot terkumpul", fontFamily = Poppins, fontSize = 12.sp, color = TextSecondary)
                }

                Spacer(Modifier.height(20.dp))

                // Mentor card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = CardDefaults.cardColors(containerColor = GreenSurface)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier         = Modifier.size(50.dp).clip(CircleShape).background(GreenMint),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(project.mentorName.take(1).uppercase(), fontSize = 20.sp, color = GreenPrimary, fontFamily = Poppins, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Mentor / Pengawas", fontFamily = Poppins, fontSize = 11.sp, color = TextSecondary)
                            Text(project.mentorName, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Saldo info
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = CardDefaults.cardColors(containerColor = White)
                ) {
                    Row(
                        modifier              = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text("Saldo kamu", fontFamily = Poppins, fontSize = 13.sp, color = TextSecondary)
                        Text(FundingResponse.formatRupiah(saldo), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GreenPrimary)
                    }
                }
            }
        }

        // Sticky buy button
        Surface(shadowElevation = 8.dp) {
            Button(
                onClick  = onBuyClick,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp).height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                enabled  = project.lotsAvailable > 0
            ) {
                Text(
                    text       = if (project.lotsAvailable > 0) "Beli Lot Sekarang" else "Lot Habis",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 16.sp
                )
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(10.dp),
        colors    = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(value, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary, textAlign = TextAlign.Center)
        }
    }
}
