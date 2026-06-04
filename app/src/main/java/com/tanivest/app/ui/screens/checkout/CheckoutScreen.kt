package com.tanivest.app.ui.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.ui.navigation.Screen
import com.tanivest.app.ui.theme.*

@Composable
fun CheckoutScreen(
    navController: NavController,
    projectId: Long,
    viewModel: CheckoutViewModel = viewModel()
) {
    val uiState      by viewModel.uiState.collectAsStateWithLifecycle()
    val paymentState by viewModel.paymentState.collectAsStateWithLifecycle()

    var showSuccessDialog by remember { mutableStateOf(false) }
    var lotsCount         by remember { mutableStateOf(1) }

    LaunchedEffect(projectId) { viewModel.loadProject(projectId) }

    LaunchedEffect(paymentState) {
        if (paymentState is CheckoutViewModel.PaymentState.Success) {
            showSuccessDialog = true
        }
    }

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
                Text("Checkout", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = TextPrimary)
            }
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is CheckoutViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            }
            is CheckoutViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text("⚠️", fontSize = 40.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(state.message, fontFamily = Poppins, color = TextSecondary, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadProject(projectId) }, colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)) {
                            Text("Coba Lagi", fontFamily = Poppins)
                        }
                    }
                }
            }
            is CheckoutViewModel.UiState.Ready -> {
                val project   = state.project
                val saldo     = state.saldo
                val totalCost = project.pricePerLot * lotsCount
                val isValid   = lotsCount > 0 && lotsCount <= project.lotsAvailable && saldo >= totalCost

                Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Ringkasan Proyek
                        Card(
                            modifier  = Modifier.fillMaxWidth(),
                            shape     = RoundedCornerShape(16.dp),
                            colors    = CardDefaults.cardColors(containerColor = White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Ringkasan Proyek", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextSecondary)
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier         = Modifier.size(52.dp).background(GreenSurface, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) { Text("🌾", fontSize = 26.sp) }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Surface(shape = RoundedCornerShape(4.dp), color = GreenMint) {
                                            Text(project.category, fontFamily = Poppins, fontSize = 9.sp, color = GreenPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(project.title, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                                        Text(project.location, fontFamily = Poppins, fontSize = 11.sp, color = TextSecondary)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Divider(color = DividerColor)
                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                    SummaryStatItem(label = "ROI", value = "${String.format("%.1f", project.roiPercentage)}%")
                                    SummaryStatItem(label = "Tenor", value = "${project.tenorMonths} bln")
                                    SummaryStatItem(label = "Lot tersisa", value = "${project.lotsAvailable}")
                                    SummaryStatItem(label = "Harga/lot", value = FundingResponse.formatRupiah(project.pricePerLot))
                                }
                            }
                        }

                        // Stepper Jumlah Lot
                        Card(
                            modifier  = Modifier.fillMaxWidth(),
                            shape     = RoundedCornerShape(16.dp),
                            colors    = CardDefaults.cardColors(containerColor = White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Jumlah Lot", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextSecondary)
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier              = Modifier.fillMaxWidth(),
                                    verticalAlignment     = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    FilledIconButton(
                                        onClick  = { if (lotsCount > 1) lotsCount-- },
                                        modifier = Modifier.size(44.dp),
                                        colors   = IconButtonDefaults.filledIconButtonColors(containerColor = GreenSurface)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Kurang", tint = GreenPrimary)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text       = "$lotsCount",
                                            fontFamily = Poppins,
                                            fontWeight = FontWeight.Bold,
                                            fontSize   = 28.sp,
                                            color      = TextPrimary
                                        )
                                        Text("lot", fontFamily = Poppins, fontSize = 12.sp, color = TextSecondary)
                                    }
                                    FilledIconButton(
                                        onClick  = { if (lotsCount < project.lotsAvailable) lotsCount++ },
                                        modifier = Modifier.size(44.dp),
                                        colors   = IconButtonDefaults.filledIconButtonColors(containerColor = GreenPrimary)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Tambah", tint = Color.White)
                                    }
                                }
                            }
                        }

                        // Rincian Biaya
                        Card(
                            modifier  = Modifier.fillMaxWidth(),
                            shape     = RoundedCornerShape(16.dp),
                            colors    = CardDefaults.cardColors(containerColor = GreenSurface),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Rincian Pembayaran", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
                                Spacer(Modifier.height(2.dp))
                                BillingRow(label = "Harga per lot", value = FundingResponse.formatRupiah(project.pricePerLot))
                                BillingRow(label = "Jumlah lot", value = "× $lotsCount")
                                Divider(color = GreenMint, thickness = 1.dp)
                                BillingRow(
                                    label    = "Total Pembayaran",
                                    value    = FundingResponse.formatRupiah(totalCost),
                                    isBold   = true,
                                    valueColor = GreenPrimary
                                )
                                Divider(color = GreenMint, thickness = 1.dp)
                                BillingRow(
                                    label      = "Saldo kamu",
                                    value      = FundingResponse.formatRupiah(saldo),
                                    valueColor = if (saldo >= totalCost) GreenSecondary else ErrorRed
                                )
                                if (saldo < totalCost) {
                                    Text(
                                        text       = "⚠ Saldo tidak mencukupi. Silakan deposit terlebih dahulu.",
                                        fontFamily = Poppins,
                                        fontSize   = 11.sp,
                                        color      = ErrorRed
                                    )
                                }
                            }
                        }

                        // Error dari payment state
                        if (paymentState is CheckoutViewModel.PaymentState.Error) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape    = RoundedCornerShape(10.dp),
                                colors   = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.08f))
                            ) {
                                Text(
                                    text       = (paymentState as CheckoutViewModel.PaymentState.Error).message,
                                    fontFamily = Poppins,
                                    fontSize   = 13.sp,
                                    color      = ErrorRed,
                                    modifier   = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    // Sticky bottom CTA
                    Surface(shadowElevation = 8.dp) {
                        Button(
                            onClick  = { viewModel.confirmPayment(projectId, lotsCount) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                                .height(52.dp),
                            shape    = RoundedCornerShape(14.dp),
                            colors   = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            enabled  = isValid && paymentState !is CheckoutViewModel.PaymentState.Processing
                        ) {
                            if (paymentState is CheckoutViewModel.PaymentState.Processing) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Konfirmasi Pembayaran", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog sukses
    if (showSuccessDialog) {
        SuccessDialog(
            onGoHome = {
                showSuccessDialog = false
                viewModel.resetPaymentState()
                navController.navigate(Screen.Home.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}

@Composable
private fun SummaryStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
        Spacer(Modifier.height(2.dp))
        Text(value, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
    }
}

@Composable
private fun BillingRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimary
) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text       = label,
            fontFamily = Poppins,
            fontSize   = if (isBold) 14.sp else 13.sp,
            fontWeight = if (isBold) FontWeight.SemiBold else FontWeight.Normal,
            color      = if (isBold) TextPrimary else TextSecondary
        )
        Text(
            text       = value,
            fontFamily = Poppins,
            fontSize   = if (isBold) 14.sp else 13.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color      = valueColor
        )
    }
}

@Composable
private fun SuccessDialog(onGoHome: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = White)) {
            Column(
                modifier            = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 52.sp)
                Spacer(Modifier.height(12.dp))
                Text("Pembayaran Berhasil!", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text(
                    text       = "Investasimu telah berhasil diproses. Cek portofolio untuk melihat hasilnya.",
                    fontFamily = Poppins,
                    fontSize   = 13.sp,
                    color      = TextSecondary,
                    textAlign  = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick  = onGoHome,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                ) {
                    Text("Kembali ke Home", fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
