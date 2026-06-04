package com.tanivest.app.ui.screens.news

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tanivest.app.ui.navigation.Screen
import com.tanivest.app.ui.theme.*

@Composable
fun NewsScreen(navController: NavController) {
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
                    "Berita Agrikultur",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 17.sp,
                    color      = TextPrimary
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding      = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier            = Modifier.padding(innerPadding)
        ) {
            items(items = staticNewsList, key = { it.id }) { news ->
                NewsCard(
                    news    = news,
                    onClick = { navController.navigate(Screen.NewsDetail.createRoute(news.id)) }
                )
            }
        }
    }
}

@Composable
private fun NewsCard(news: NewsItem, onClick: () -> Unit) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier         = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(GreenSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(news.emoji, fontSize = 42.sp)
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                    shape    = RoundedCornerShape(6.dp),
                    color    = GreenPrimary
                ) {
                    Text(
                        text       = news.category,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 10.sp,
                        color      = White,
                        modifier   = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text       = news.title,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 14.sp,
                    color      = TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text       = news.summary,
                    fontFamily = Poppins,
                    fontSize   = 12.sp,
                    color      = TextSecondary,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = GreenMint
                    ) {
                        Text(
                            text       = news.date,
                            fontFamily = Poppins,
                            fontSize   = 10.sp,
                            color      = GreenPrimary,
                            modifier   = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}