// app/src/main/java/com/tanivest/app/ui/screens/deposit/DepositScreen.kt
package com.tanivest.app.ui.screens.deposit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.ui.theme.*

@Composable
fun DepositScreen(
    navController: NavController,
    viewModel: DepositViewModel = viewModel()
) {
    val depositState   by viewModel.depositState.collectAsStateWithLifecycle()
    val currentBalance by viewModel.currentBalance.collectAsStateWithLifecycle()

    var amountInput        by remember { mutableStateOf("") }
    var showSuccessDialog  by remember { mutableStateOf(false) }
    var successBalance     by remember { mutableStateOf(0L) }

    LaunchedEffect(depositState) {
        if (depositState is DepositViewModel.DepositState.Success) {
            val newBal       = (depositState as DepositViewModel.DepositState.Success).newBalance
            successBalance   = newBal
            showSuccessDialog = true
            amountInput       = ""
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
                Text(
                    "Top Up Saldo",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 17.sp,
                    color      = TextPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Current balance card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(GreenPrimary, GreenSecondary)), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Saldo Saat Ini", fontFamily = Poppins, fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(4.dp))
                    // Fix #8: saldo langsung dari currentBalance (ter-update setelah deposit sukses)
                    Text(
                        FundingResponse.formatRupiah(currentBalance),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 26.sp,
                        color      = Color.White
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                "Nominal Deposit",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 15.sp,
                color      = TextPrimary
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value         = amountInput,
                onValueChange = { amountInput = it.filter { c -> c.isDigit() } },
                placeholder   = { Text("Masukkan nominal...", fontFamily = Poppins, color = TextHint) },
                prefix        = { Text("Rp ", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = TextPrimary) },
                modifier      = Modifier.fillMaxWidth(),
                shape         = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = GreenPrimary,
                    unfocusedBorderColor    = DividerColor,
                    focusedContainerColor   = White,
                    unfocusedContainerColor = White
                ),
                isError        = depositState is DepositViewModel.DepositState.Error,
                supportingText = {
                    if (depositState is DepositViewModel.DepositState.Error) {
                        Text(
                            (depositState as DepositViewModel.DepositState.Error).message,
                            color      = ErrorRed,
                            fontFamily = Poppins,
                            fontSize   = 11.sp
                        )
                    }
                }
            )

            Spacer(Modifier.height(16.dp))

            // Quick amount chips
            Text("Pilih nominal cepat", fontFamily = Poppins, fontSize = 13.sp, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            val quickAmounts = listOf(50_000L, 100_000L, 250_000L, 500_000L, 1_000_000L, 2_000_000L)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quickAmounts.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { amount ->
                            Surface(
                                modifier  = Modifier.weight(1f).clickable { amountInput = amount.toString() },
                                shape     = RoundedCornerShape(10.dp),
                                color     = if (amountInput == amount.toString()) GreenPrimary else GreenSurface
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        text       = formatShort(amount),
                                        fontFamily = Poppins,
                                        fontSize   = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color      = if (amountInput == amount.toString()) Color.White else GreenPrimary
                                    )
                                }
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick   = {
                    val amount = amountInput.toLongOrNull() ?: 0L
                    viewModel.deposit(amount)
                },
                modifier  = Modifier.fillMaxWidth().height(52.dp),
                shape     = RoundedCornerShape(14.dp),
                colors    = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                enabled   = amountInput.isNotEmpty()
                        && (amountInput.toLongOrNull() ?: 0L) > 0
                        && depositState !is DepositViewModel.DepositState.Processing
            ) {
                if (depositState is DepositViewModel.DepositState.Processing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        "Deposit Sekarang",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 16.sp
                    )
                }
            }
        }
    }

    if (showSuccessDialog) {
        Dialog(onDismissRequest = {}) {
            Card(
                shape  = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier            = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector        = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint               = GreenPrimary,
                        modifier           = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text       = "Deposit Berhasil!",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 20.sp,
                        color      = TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text       = "Saldo Anda sekarang",
                        fontFamily = Poppins,
                        fontSize   = 13.sp,
                        color      = TextSecondary,
                        textAlign  = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text       = FundingResponse.formatRupiah(successBalance),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 22.sp,
                        color      = GreenPrimary
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick  = {
                            showSuccessDialog = false
                            viewModel.resetState()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Text(
                            "OK",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatShort(amount: Long): String {
    return when {
        amount >= 1_000_000L -> "Rp${amount / 1_000_000}jt"
        amount >= 1_000L     -> "Rp${amount / 1_000}rb"
        else                 -> "Rp$amount"
    }
}