package com.tanivest.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tanivest.app.ui.components.TanivestPasswordTextField
import com.tanivest.app.ui.components.TanivestPrimaryButton
import com.tanivest.app.ui.components.TanivestTextField
import com.tanivest.app.ui.navigation.Screen
import com.tanivest.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Navigasi ke Home kalau login berhasil
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    // Tampilkan snackbar kalau ada error
    LaunchedEffect(uiState) {
        if (uiState is AuthViewModel.AuthUiState.Error) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    (uiState as AuthViewModel.AuthUiState.Error).message
                )
            }
            viewModel.resetState()
        }
    }

    val isLoading = uiState is AuthViewModel.AuthUiState.Loading

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = OffWhite
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo
            Text(text = "🌿", fontSize = 52.sp)
            Spacer(Modifier.height(16.dp))

            Text(
                text = "Selamat Datang",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = TextPrimary
            )
            Text(
                text = "Login ke akun Tanivestmu",
                fontFamily = Poppins,
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(36.dp))

            // Email
            TanivestTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Alamat Email",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            // Password
            TanivestPasswordTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Kata Sandi",
                imeAction = ImeAction.Done,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(28.dp))

            // Login button
            TanivestPrimaryButton(
                text = "Login",
                onClick = { viewModel.login(email, password) },
                isLoading = isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            // Register link
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Belum punya akun? ",
                    fontFamily = Poppins,
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = "Register",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    color = GreenPrimary,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable {
                        viewModel.resetState()
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
        }
    }
}
