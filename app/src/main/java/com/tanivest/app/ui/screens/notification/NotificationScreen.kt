package com.tanivest.app.ui.screens.notification

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tanivest.app.ui.theme.*

@Composable
fun NotificationScreen(navController: NavController) {
    Scaffold(
        containerColor = OffWhite,
        topBar = {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                }
                Text(
                    text       = "Notifikasi",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 17.sp,
                    color      = TextPrimary
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier         = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.padding(horizontal = 40.dp)
            ) {
                Icon(
                    imageVector        = Icons.Outlined.NotificationsNone,
                    contentDescription = null,
                    tint               = GreenPrimary.copy(alpha = 0.4f),
                    modifier           = Modifier.size(80.dp)
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    text       = "Belum ada notifikasi baru",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 16.sp,
                    color      = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text       = "Kami akan memberitahu kamu tentang aktivitas investasi, update proyek, dan informasi penting lainnya di sini.",
                    fontFamily = Poppins,
                    fontSize   = 13.sp,
                    color      = TextSecondary,
                    textAlign  = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(32.dp))
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    colors  = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary)
                ) {
                    Text(
                        text       = "Kembali",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}