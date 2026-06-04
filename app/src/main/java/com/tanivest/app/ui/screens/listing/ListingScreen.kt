package com.tanivest.app.ui.screens.listing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.ui.components.CategoryFilterChip
import com.tanivest.app.ui.navigation.Screen
import com.tanivest.app.ui.navigation.TanivestBottomNavBar
import com.tanivest.app.ui.theme.*

@Composable
fun ListingScreen(
    navController: NavController,
    viewModel: ListingViewModel = viewModel()
) {
    val uiState          by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery      by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = OffWhite,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header dengan tombol Back
                Row(
                    modifier          = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                    Text(
                        text       = "Jelajah Pendanaan",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 18.sp,
                        color      = TextPrimary
                    )
                }
                // Search Bar
                OutlinedTextField(
                    value         = searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder   = {
                        Text("Cari nama proyek...", fontFamily = Poppins, fontSize = 14.sp, color = TextHint)
                    },
                    leadingIcon   = {
                        Icon(Icons.Filled.Search, contentDescription = "Cari", tint = TextSecondary)
                    },
                    modifier      = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape         = RoundedCornerShape(12.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor      = GreenPrimary,
                        unfocusedBorderColor    = DividerColor,
                        focusedContainerColor   = White,
                        unfocusedContainerColor = White
                    ),
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                // Filter chips
                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(viewModel.categories) { category ->
                        CategoryFilterChip(
                            label      = category,
                            isSelected = category == selectedCategory,
                            onClick    = { viewModel.onCategorySelected(category) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Divider(color = DividerColor, thickness = 1.dp)
            }
        },
        bottomBar = { TanivestBottomNavBar(navController = navController) }
    ) { innerPadding ->
        when (val state = uiState) {
            is ListingViewModel.UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            }
            is ListingViewModel.UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text("⚠️", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(state.message, fontFamily = Poppins, color = TextSecondary, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = viewModel::retry, colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)) {
                            Text("Coba Lagi", fontFamily = Poppins)
                        }
                    }
                }
            }
            is ListingViewModel.UiState.Success -> {
                if (state.projects.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔍", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("Proyek tidak ditemukan", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("Coba kata kunci atau filter lain", fontFamily = Poppins, fontSize = 13.sp, color = TextSecondary)
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding      = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier            = Modifier.padding(innerPadding)
                    ) {
                        items(items = state.projects, key = { it.id }) { project ->
                            ProjectListItem(
                                project = project,
                                onClick = {
                                    navController.navigate(Screen.FundingDetail.createRoute(project.id.toString()))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectListItem(project: FundingResponse, onClick: () -> Unit) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick   = onClick
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(72.dp),
                shape    = RoundedCornerShape(12.dp),
                color    = GreenSurface
            ) {
                Box(contentAlignment = Alignment.Center) { Text("🌾", fontSize = 28.sp) }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(shape = RoundedCornerShape(4.dp), color = GreenMint) {
                    Text(
                        text       = project.category,
                        fontFamily = Poppins,
                        fontSize   = 9.sp,
                        color      = GreenPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(project.title, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
                Text(project.location, fontFamily = Poppins, fontSize = 11.sp, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column {
                        Text("Harga/lot", fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
                        Text(project.formattedPricePerLot, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GreenSecondary)
                    }
                    Column {
                        Text("ROI", fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
                        Text("${String.format("%.1f", project.roiPercentage)}%", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GreenPrimary)
                    }
                    Column {
                        Text("Tenor", fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
                        Text("${project.tenorMonths} bln", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress   = project.soldFraction.coerceIn(0f, 1f),
                    modifier   = Modifier.fillMaxWidth().height(4.dp),
                    color      = GreenSecondary,
                    trackColor = GreenSurface
                )
                Spacer(Modifier.height(2.dp))
                Text("${project.soldLots}/${project.totalLots} lot terjual", fontFamily = Poppins, fontSize = 10.sp, color = TextSecondary)
            }
        }
    }
}
