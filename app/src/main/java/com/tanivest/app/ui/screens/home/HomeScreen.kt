package com.tanivest.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.ui.components.FundingCard
import com.tanivest.app.ui.navigation.Screen
import com.tanivest.app.ui.navigation.TanivestBottomNavBar
import com.tanivest.app.ui.theme.*

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadHomeData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = OffWhite,
        bottomBar = { TanivestBottomNavBar(navController = navController) }
    ) { innerPadding ->
        when (val state = uiState) {
            is HomeViewModel.UiState.Loading -> HomeLoadingContent(Modifier.padding(innerPadding))
            is HomeViewModel.UiState.Error   -> HomeErrorContent(
                message  = state.message,
                onRetry  = viewModel::retry,
                modifier = Modifier.padding(innerPadding)
            )
            is HomeViewModel.UiState.Success -> HomeSuccessContent(
                state         = state,
                navController = navController,
                modifier      = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun HomeLoadingContent(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = GreenPrimary, strokeWidth = 3.dp, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(16.dp))
            Text("Memuat data...", fontFamily = Poppins, fontSize = 14.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun HomeErrorContent(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Text("⚠️", fontSize = 48.sp)
            Spacer(Modifier.height(16.dp))
            Text("Gagal memuat data", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
            Spacer(Modifier.height(8.dp))
            Text(message, fontFamily = Poppins, fontSize = 13.sp, color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onRetry,
                colors  = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape   = RoundedCornerShape(12.dp)
            ) {
                Text("Coba Lagi", fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun HomeSuccessContent(
    state: HomeViewModel.UiState.Success,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        HomeTopBar(
            navController   = navController,
            hasNotification = state.hasNotification
        )
        BalanceCard(
            userName             = state.userName,
            balance              = state.balance,
            balanceChangePercent = state.balanceChangePercent,
            onDepositClick       = { navController.navigate(Screen.Deposit.route) }
        )
        Spacer(Modifier.height(24.dp))
        QuickActionSection(navController = navController)
        Spacer(Modifier.height(24.dp))
        PopularFundingSection(fundings = state.popularFundings, navController = navController)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun HomeTopBar(
    navController: NavController,
    hasNotification: Boolean = false
) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier         = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(GreenPrimary),
                contentAlignment = Alignment.Center
            ) { Text("🌿", fontSize = 18.sp) }
            Spacer(Modifier.width(8.dp))
            Text(
                "Tanivest",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp,
                color      = GreenPrimary
            )
        }
        if (hasNotification) {
            BadgedBox(badge = { Badge(containerColor = ErrorRed) {} }) {
                IconButton(onClick = { navController.navigate(Screen.Notification.route) }) {
                    Icon(Icons.Filled.Notifications, contentDescription = "Notifikasi", tint = TextPrimary)
                }
            }
        } else {
            IconButton(onClick = { navController.navigate(Screen.Notification.route) }) {
                Icon(Icons.Filled.Notifications, contentDescription = "Notifikasi", tint = TextPrimary)
            }
        }
    }
}

@Composable
private fun BalanceCard(
    userName: String,
    balance: Long,
    balanceChangePercent: Double,
    onDepositClick: () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(colors = listOf(GreenPrimary, GreenSecondary))
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text       = "Halo, $userName 👋",
                    fontFamily = Poppins,
                    fontSize   = 14.sp,
                    color      = White.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text       = formatRupiah(balance),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 28.sp,
                    color      = White
                )
                Spacer(Modifier.height(4.dp))
                val changeText  = if (balanceChangePercent >= 0) "+%.1f%%".format(balanceChangePercent)
                else "%.1f%%".format(balanceChangePercent)
                val changeColor = if (balanceChangePercent >= 0) Color(0xFFB8F5C8) else Color(0xFFFFB3B3)
                Text(text = changeText, fontFamily = Poppins, fontSize = 12.sp, color = changeColor)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick        = onDepositClick,
                    colors         = ButtonDefaults.buttonColors(containerColor = White),
                    shape          = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        "+ Deposit",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 13.sp,
                        color      = GreenPrimary
                    )
                }
            }
        }
    }
}

private data class QuickAction(val icon: ImageVector, val label: String, val route: String)

@Composable
private fun QuickActionSection(navController: NavController) {
    val actions = listOf(
        QuickAction(Icons.Outlined.Spa,     "Jelajah", Screen.FundingList.route),
        QuickAction(Icons.Outlined.Article, "Berita",  Screen.News.route)
    )
    Column(
        modifier            = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Aksi Cepat",
            fontFamily  = Poppins,
            fontWeight  = FontWeight.Bold,
            fontSize    = 16.sp,
            color       = TextPrimary,
            textAlign   = TextAlign.Left,
            modifier    = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        // FIX: Pakai spacedBy untuk jarak tengah, dan weight(1f) di Card agar melebar seimbang
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            actions.forEach { action ->
                Card(
                    modifier  = Modifier.weight(1f), // Kunci biar tombolnya melebar penuh
                    shape     = RoundedCornerShape(14.dp),
                    colors    = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    onClick   = { navController.navigate(action.route) }
                ) {
                    Column(
                        modifier            = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier         = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GreenSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                action.icon,
                                contentDescription = null,
                                tint               = GreenPrimary,
                                modifier           = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            action.label,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize   = 12.sp,
                            color      = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PopularFundingSection(fundings: List<FundingResponse>, navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                "Pendanaan Populer",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp,
                color      = TextPrimary
            )
            TextButton(onClick = { navController.navigate(Screen.FundingList.route) }) {
                Text("Lihat Semua", fontFamily = Poppins, fontSize = 12.sp, color = GreenPrimary)
            }
        }
        Spacer(Modifier.height(8.dp))
        if (fundings.isEmpty()) {
            Box(
                modifier         = Modifier.fillMaxWidth().height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Belum ada pendanaan tersedia",
                    fontFamily = Poppins,
                    fontSize   = 13.sp,
                    color      = TextSecondary
                )
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(fundings) { funding ->
                    FundingCard(
                        funding = funding,
                        onClick = {
                            navController.navigate(
                                Screen.FundingDetail.createRoute(funding.id.toString())
                            )
                        }
                    )
                }
            }
        }
    }
}

private fun formatRupiah(amount: Long): String {
    val formatted = String.format("%,d", amount).replace(',', '.')
    return "Rp $formatted"
}