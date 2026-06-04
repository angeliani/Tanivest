package com.tanivest.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tanivest.app.ui.screens.auth.AuthViewModel
import com.tanivest.app.ui.navigation.TanivestBottomNavBar
import com.tanivest.app.ui.theme.*

@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState     by viewModel.uiState.collectAsStateWithLifecycle()
    val logoutState by authViewModel.logoutState.collectAsStateWithLifecycle()

    var showLogoutDialog by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadProfile()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = OffWhite,
        topBar = {
            Row(
                modifier          = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text       = "Akun Saya",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 20.sp,
                    color      = TextPrimary
                )
            }
        },
        bottomBar = { TanivestBottomNavBar(navController = navController) }
    ) { innerPadding ->
        when (val state = uiState) {
            is ProfileViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            }
            is ProfileViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier            = Modifier.padding(24.dp)
                    ) {
                        Text("⚠️", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(state.message, fontFamily = Poppins, color = TextSecondary)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = viewModel::loadProfile,
                            colors  = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            shape   = RoundedCornerShape(12.dp)
                        ) {
                            Text("Coba Lagi", fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            is ProfileViewModel.UiState.Success -> {
                ProfileContent(
                    state         = state,
                    innerPadding  = innerPadding,
                    onLogoutClick = { showLogoutDialog = true }
                )
            }
        }
    }

    if (showLogoutDialog) {
        Dialog(onDismissRequest = { showLogoutDialog = false }) {
            Card(
                shape  = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier            = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🚪", fontSize = 40.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text       = "Keluar Akun",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 18.sp,
                        color      = TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text       = "Apakah Anda yakin ingin keluar dari akun ini?",
                        fontFamily = Poppins,
                        fontSize   = 13.sp,
                        color      = TextSecondary,
                        textAlign  = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick  = { showLogoutDialog = false },
                            modifier = Modifier.weight(1f),
                            shape    = RoundedCornerShape(12.dp),
                            colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                        ) {
                            Text("Batal", fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick  = {
                                showLogoutDialog = false
                                authViewModel.logout()
                            },
                            modifier = Modifier.weight(1f),
                            shape    = RoundedCornerShape(12.dp),
                            colors   = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                        ) {
                            if (logoutState is AuthViewModel.LogoutState.Processing) {
                                CircularProgressIndicator(
                                    modifier    = Modifier.size(18.dp),
                                    color       = White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Keluar", fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileContent(
    state: ProfileViewModel.UiState.Success,
    innerPadding: PaddingValues,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Card(
            modifier  = Modifier.fillMaxWidth(),
            shape     = RoundedCornerShape(20.dp),
            colors    = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(colors = listOf(GreenPrimary, GreenSecondary)))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier         = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 36.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    // FIX #4: state.name selalu nama asli dari Auth metadata
                    Text(
                        text       = state.name,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 18.sp,
                        color      = White
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text       = "Investor Aktif",
                            fontFamily = Poppins,
                            fontSize   = 12.sp,
                            color      = White,
                            modifier   = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ProfileInfoRow(icon = Icons.Filled.Person, label = "Nama Lengkap", value = state.name)
                ProfileInfoRow(icon = Icons.Filled.Email,  label = "Email",        value = state.email)
                Divider(color = OffWhite, thickness = 1.dp)

                Row(
                    modifier          = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier         = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GreenSurface),
                        contentAlignment = Alignment.Center
                    ) { Text("💰", fontSize = 18.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Saldo", fontFamily = Poppins, fontSize = 12.sp, color = TextSecondary)
                        Text(
                            text       = formatRupiah(state.saldo),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp,
                            color      = GreenPrimary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick  = onLogoutClick,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape    = RoundedCornerShape(14.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = ErrorRed)
        ) {
            Icon(
                imageVector        = Icons.Filled.ExitToApp,
                contentDescription = null,
                tint               = White,
                modifier           = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text       = "Keluar",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize   = 15.sp,
                color      = White
            )
        }
    }
}

@Composable
private fun ProfileInfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier         = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(GreenSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, fontFamily = Poppins, fontSize = 11.sp, color = TextSecondary)
            Text(value, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
        }
    }
}

private fun formatRupiah(amount: Long): String {
    val formatted = String.format("%,d", amount).replace(',', '.')
    return "Rp $formatted"
}