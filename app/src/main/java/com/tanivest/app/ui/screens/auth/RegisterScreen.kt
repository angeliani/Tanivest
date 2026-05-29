package com.tanivest.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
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
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val isLoading = uiState is AuthViewModel.AuthUiState.Loading

    // Kalau registrasi sukses → ke Login
    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthViewModel.AuthUiState.Success -> {
                scope.launch {
                    snackbarHostState.showSnackbar(state.message)
                }
                viewModel.resetState()
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Register.route) { inclusive = true }
                }
            }
            is AuthViewModel.AuthUiState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar(state.message)
                }
                viewModel.resetState()
            }
            else -> {}
        }
    }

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
            Text(text = "🌿", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))

            Text(
                text = "Halo pengguna baru!",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = TextPrimary
            )
            Text(
                text = "Buat akunmu terlebih dahulu",
                fontFamily = Poppins,
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(28.dp))

            // Nama Lengkap
            TanivestTextField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = "Nama Lengkap",
                leadingIcon = Icons.Outlined.Person,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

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

            Spacer(Modifier.height(12.dp))

            // Password
            TanivestPasswordTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Kata Sandi",
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Konfirmasi Password
            TanivestPasswordTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    confirmPasswordError = null
                },
                placeholder = "Konfirmasi Kata Sandi",
                isError = confirmPasswordError != null,
                errorMessage = confirmPasswordError,
                imeAction = ImeAction.Done,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(28.dp))

            // Tombol daftar
            TanivestPrimaryButton(
                text = "Daftar Sekarang",
                onClick = {
                    if (password != confirmPassword) {
                        confirmPasswordError = "Konfirmasi password tidak cocok"
                        return@TanivestPrimaryButton
                    }
                    viewModel.register(fullName, email, password)
                },
                isLoading = isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            // Login link
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah memiliki akun? ",
                    fontFamily = Poppins,
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = "Login",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    color = GreenPrimary,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable {
                        viewModel.resetState()
                        navController.navigate(Screen.Login.route)
                    }
                )
            }
        }
    }
}
