package com.example.ternakku.ui.screens

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import com.example.ternakku.viewmodel.AuthViewModel

// Layar pendaftaran akun baru (Register) pada aplikasi TernakKU
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    // Mengamati state UI (loading, error, sukses) dari AuthViewModel
    val state by viewModel.uiState.collectAsState()

    // State input form pendaftaran
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Validasi format email dan panjang minimal password (6 karakter)
    val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val showEmailError = email.isNotEmpty() && !isEmailValid
    val isPasswordValid = password.length >= 6
    val showPasswordError = password.isNotEmpty() && !isPasswordValid

    // Warna tema utama, overlay gelap, dan bayangan teks
    val barnRed = Color(0xFFB71C1C)
    val darkOverlay = Color(0x66000000)
    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.75f),
        offset = Offset(2f, 2f),
        blurRadius = 4f
    )

    // Gaya warna transparan (glassmorphism) untuk OutlinedTextField
    val glassTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
        errorBorderColor = Color(0xFFFF8A80),
        cursorColor = Color.White,
        focusedContainerColor = Color.Black.copy(alpha = 0.30f),
        unfocusedContainerColor = Color.Black.copy(alpha = 0.25f),
        errorContainerColor = Color.Black.copy(alpha = 0.30f)
    )

    // Otomatis kembali ke layar Login jika registrasi berhasil, lalu reset state ViewModel
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.resetState()
            onRegisterSuccess()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Gambar latar belakang layar Register
        Image(
            painter = painterResource(id = R.drawable.bg_ternak),
            contentDescription = stringResource(id = R.string.desc_bg_register),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay gradasi gelap agar teks putih tetap terbaca jelas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x44000000),
                            darkOverlay,
                            Color(0x88000000)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Kartu form registrasi bergaya transparan (glassmorphism)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Judul dan subjudul halaman pendaftaran
                Text(
                    text = stringResource(id = R.string.title_daftar_akun),
                    style = MaterialTheme.typography.headlineMedium.copy(shadow = textShadow),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = stringResource(id = R.string.subtitle_register),
                    style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
                    color = Color.White.copy(alpha = 0.92f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Input Username
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = {
                        Text(
                            text = stringResource(id = R.string.label_username),
                            style = LocalTextStyle.current.copy(shadow = textShadow),
                            color = Color.White
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Input Email dengan validasi format dan keyboard khusus email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = {
                        Text(
                            text = stringResource(id = R.string.label_email),
                            style = LocalTextStyle.current.copy(shadow = textShadow),
                            color = Color.White
                        )
                    },
                    isError = showEmailError,
                    supportingText = if (showEmailError) {
                        {
                            Text(
                                text = stringResource(id = R.string.error_email_tidak_valid),
                                color = Color(0xFFFFCDD2),
                                style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow)
                            )
                        }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Input Password dengan validasi minimal 6 karakter
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(
                            text = stringResource(id = R.string.label_password),
                            style = LocalTextStyle.current.copy(shadow = textShadow),
                            color = Color.White
                        )
                    },
                    isError = showPasswordError,
                    supportingText = if (showPasswordError) {
                        {
                            Text(
                                text = stringResource(id = R.string.error_password_minimal),
                                color = Color(0xFFFFCDD2),
                                style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow)
                            )
                        }
                    } else null,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                // Menampilkan pesan error dari backend jika registrasi gagal
                if (state.errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.errorMessage!!,
                        color = Color(0xFFFFCDD2),
                        style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Tombol Daftar (aktif jika tidak loading, username terisi, email valid, & password >= 6 karakter)
                Button(
                    onClick = { viewModel.register(username.trim(), email.trim(), password) },
                    enabled = !state.isLoading &&
                            username.isNotBlank() &&
                            isEmailValid &&
                            isPasswordValid,
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = barnRed,
                        contentColor = Color.White,
                        disabledContainerColor = barnRed.copy(alpha = 0.55f),
                        disabledContentColor = Color.White.copy(alpha = 0.75f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.btn_daftar),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            style = LocalTextStyle.current.copy(shadow = textShadow)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tombol navigasi kembali ke halaman Login
                TextButton(onClick = onBackToLogin) {
                    Text(
                        text = stringResource(id = R.string.link_sudah_punya_akun),
                        style = LocalTextStyle.current.copy(shadow = textShadow),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}