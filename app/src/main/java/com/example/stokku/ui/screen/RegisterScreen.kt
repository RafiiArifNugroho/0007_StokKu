package com.example.stokku.ui.screen

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.stokku.viewmodel.AuthState
import com.example.stokku.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    val authState by viewModel.authState.collectAsState()
    val isLoading = authState is AuthState.Loading

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            onRegisterSuccess()
            viewModel.resetState()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Registrasi Staf Baru",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = if (it.isBlank()) "Nama wajib diisi" else null },
                label = { Text("Nama Lengkap") },
                singleLine = true,
                isError = nameError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (nameError != null) {
                Text(text = nameError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { 
                    email = it
                    emailError = when {
                        it.isBlank() -> "Email wajib diisi"
                        !Patterns.EMAIL_ADDRESS.matcher(it).matches() -> "Format email tidak valid"
                        else -> null
                    }
                },
                label = { Text("Email") },
                singleLine = true,
                isError = emailError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            if (emailError != null) {
                Text(text = emailError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { 
                    password = it
                    passwordError = when {
                        it.isBlank() -> "Kata sandi wajib diisi"
                        it.length < 8 -> "Kata sandi minimal 8 karakter"
                        else -> null
                    }
                    confirmError = if (confirmPassword.isNotEmpty() && confirmPassword != it) "Konfirmasi kata sandi tidak sama" else null
                },
                label = { Text("Kata Sandi") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = passwordError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (passwordError != null) {
                Text(text = passwordError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { 
                    confirmPassword = it
                    confirmError = when {
                        it.isBlank() -> "Konfirmasi kata sandi wajib diisi"
                        it != password -> "Konfirmasi kata sandi tidak sama"
                        else -> null
                    }
                },
                label = { Text("Konfirmasi Kata Sandi") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = confirmError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (confirmError != null) {
                Text(text = confirmError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    nameError = if (name.isBlank()) "Nama wajib diisi" else null
                    emailError = if (email.isBlank()) {
                        "Email wajib diisi"
                    } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        "Format email tidak valid"
                    } else {
                        null
                    }
                    passwordError = if (password.length < 8) "Kata sandi minimal 8 karakter" else null
                    confirmError = if (password != confirmPassword) "Konfirmasi kata sandi tidak sama" else null

                    if (nameError == null && emailError == null && passwordError == null && confirmError == null) {
                        viewModel.register(name, email, password)
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Daftar")
                }
            }

            if (authState is AuthState.Error) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = (authState as AuthState.Error).message, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onNavigateLogin) {
                Text("Sudah punya akun? Masuk")
            }
        }
    }
}
