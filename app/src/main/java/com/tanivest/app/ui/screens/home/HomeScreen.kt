package com.tanivest.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tanivest.app.data.model.Funding
import com.tanivest.app.ui.components.FundingCard
import com.tanivest.app.ui.navigation.Screen
import com.tanivest.app.ui.navigation.TanivestBottomNavBar
import com.tanivest.app.ui.theme.*

/**
 * HomeScreen.kt — Halaman utama / Dashboard investor.
 * Path: app/src/main/java/com/tanivest/app/ui/screens/home/HomeScreen.kt
 *
 * Menampilkan:
 *  - Header (nama pengguna & saldo aktif)
 *  - Quick action buttons (Pendanaan, Berita, Informasi, Watchlist)
 *  - Daftar "Pendanaan Paling Populer" (LazyRow horizontal scroll)
 *  - BottomNavBar dari Tahap 1
 *
 * Menggunakan MVVM: data dari HomeViewModel via StateFlow.
 * Kompatibel API 24+.
 */
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = OffWhite,
        bottomBar = {
            TanivestBottomNavBar(navController = navController)
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is HomeViewModel.UiState.Loading -> {
                HomeLoadingContent(modifier = Modifier.padding(innerPadding))
            }
            is HomeViewModel.UiState.Error -> {
                HomeErrorContent(
                    message  = state.message,
                    onRetry  = viewModel::retry,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            is HomeViewModel.UiState.Success -> {
                HomeSuccessContent(
                    state         = state,
                    navController = navController,
                    modifier      = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

// ── Loading state ────────────────────────────────────────────────────────────
@Composable
private fun HomeLoadingContent(modifier: Modifier = Modifier) {
    Box(
        modifier          = modifier.fillMaxSize(),
        contentAlignment  = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color        = GreenPrimary,
                strokeWidth  = 3.dp,
                modifier     = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text       = "Memuat data...",
                fontFamily = Poppins,
                fontSize   = 14.sp,
                color      = TextSecondary
            )
        }
    }
}

// ── Error state ───────────────────────────────────────────────────────────────
@Composable
private fun HomeErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier          = modifier.fillMaxSize(),
        contentAlignment  = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier            = Modifier.padding(24.dp)
        ) {
            Text(text = "⚠️", fontSize = 48.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                text       = "Gagal memuat data",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp,
                color      = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text      = message,
                fontFamily = Poppins,
                fontSize  = 13.sp,
                color     = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onRetry,
                colors  = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape   = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text       = "Coba Lagi",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ── Success / Main content ────────────────────────────────────────────────────
@Composable
private fun HomeSuccessContent(
    state: HomeViewModel.UiState.Success,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ── Top app bar ────────────────────────────────────────────────────
        HomeTopBar(
            navController = navController
        )

        // ── Saldo / Balance Card ───────────────────────────────────────────
        BalanceCard(
            userName            = state.userName,
            balance             = state.balance,
            balanceChangePercent = state.balanceChangePercent,
            onDepositClick      = { navController.navigate(Screen.Deposit.route) }
        )

        Spacer(Modifier.height(20.dp))

        // ── Quick Action buttons ───────────────────────────────────────────
        QuickActionRow(navController = navController)

        Spacer(Modifier.height(24.dp))

        // ── Pendanaan Populer ──────────────────────────────────────────────
        PopularFundingSection(
            fundings      = state.popularFundings,
            navController = navController
        )

        Spacer(Modifier.height(24.dp))
    }
}

// ── Top App Bar (logo + notif) ───────────────────────────────────────────────
@Composable
private fun HomeTopBar(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment      = Alignment.CenterVertically,
        horizontalArrangement  = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Logo icon placeholder
            Box(
                modifier         = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(GreenPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🌿", fontSize = 18.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text       = "Tanivest",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp,
                color      = GreenPrimary
            )
        }

        // Notifikasi badge
        BadgedBox(
            badge = {
                Badge(containerColor = ErrorRed) {}
            }
        ) {
            IconButton(onClick = { /* TODO: navigate to notifications */ }) {
                Icon(
                    imageVector        = Icons.Filled.Notifications,
                    contentDescription = "Notifikasi",
                    tint               = TextPrimary
                )
            }
        }
    }
}

// ── Balance Card ─────────────────────────────────────────────────────────────
@Composable
private fun BalanceCard(
    userName: String,
    balance: Long,
    balanceChangePercent: Double,
    onDepositClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape  = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            GreenPrimary,
                            GreenSecondary
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                // Sapa pengguna
                Text(
                    text       = "Hi, $userName!",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 20.sp,
                    color      = White
                )
                Text(
                    text       = "Ini adalah keuanganmu.",
                    fontFamily = Poppins,
                    fontSize   = 13.sp,
                    color      = White.copy(alpha = 0.8f)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text       = "Saldo aktif",
                    fontFamily = Poppins,
                    fontSize   = 12.sp,
                    color      = White.copy(alpha = 0.75f)
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text       = Funding.formatRupiah(balance),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 28.sp,
                    color      = White
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Perubahan persen
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = White.copy(alpha = 0.2f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(text = "↗", fontSize = 12.sp, color = White)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text       = "+${String.format("%.1f", balanceChangePercent)}% bulan ini",
                                fontFamily = Poppins,
                                fontSize   = 11.sp,
                                color      = White
                            )
                        }
                    }

                    // Tombol Deposit
                    Button(
                        onClick = onDepositClick,
                        colors  = ButtonDefaults.buttonColors(
                            containerColor = White,
                            contentColor   = GreenPrimary
                        ),
                        shape    = RoundedCornerShape(50.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text       = "Deposit",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 13.sp
                        )
                    }
                }
            }
        }
    }
}

// ── Quick Action Row (Pendanaan, Berita, Informasi, Watchlist) ───────────────
@Composable
private fun QuickActionRow(navController: NavController) {
    data class QuickAction(
        val label: String,
        val icon: ImageVector,
        val route: String
    )

    val actions = listOf(
        QuickAction("Pendanaan", Icons.Outlined.Spa,          Screen.FundingList.route),
        QuickAction("Berita",    Icons.Outlined.Article,       Screen.News.route),
        QuickAction("Informasi", Icons.Outlined.Info,          Screen.News.route),    // reuse news route
        QuickAction("Watchlist", Icons.Outlined.BookmarkBorder, Screen.Portfolio.route) // reuse portfolio
    )

    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        actions.forEach { action ->
            QuickActionItem(
                label   = action.label,
                icon    = action.icon,
                onClick = { navController.navigate(action.route) }
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick  = onClick,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(GreenSurface)
        ) {
            Icon(
                imageVector        = icon,
                contentDescription = label,
                tint               = GreenPrimary,
                modifier           = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text       = label,
            fontFamily = Poppins,
            fontSize   = 11.sp,
            color      = TextPrimary,
            textAlign  = TextAlign.Center
        )
    }
}

// ── Popular Funding Section ──────────────────────────────────────────────────
@Composable
private fun PopularFundingSection(
    fundings: List<Funding>,
    navController: NavController
) {
    Column {
        // Header baris
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                text       = "Pendanaan paling populer",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp,
                color      = TextPrimary
            )
            TextButton(
                onClick = { navController.navigate(Screen.FundingList.route) }
            ) {
                Text(
                    text       = "Lihat Semua",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp,
                    color      = GreenSecondary
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Horizontal scroll list
        if (fundings.isEmpty()) {
            Box(
                modifier         = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "Belum ada pendanaan tersedia",
                    fontFamily = Poppins,
                    color      = TextSecondary,
                    fontSize   = 14.sp
                )
            }
        } else {
            LazyRow(
                contentPadding        = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = fundings,
                    key   = { it.id }
                ) { funding ->
                    FundingCard(
                        funding = funding,
                        onClick = {
                            navController.navigate(
                                Screen.FundingDetail.createRoute(funding.id)
                            )
                        }
                    )
                }
            }
        }
    }
}
