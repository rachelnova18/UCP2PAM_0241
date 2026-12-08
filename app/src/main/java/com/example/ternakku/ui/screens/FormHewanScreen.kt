package com.example.ternakku.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    viewModel: HewanViewModel,
    hewan: Hewan?,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = hewan != null

    var nama by remember { mutableStateOf(hewan?.nama ?: "") }
    var jenis by remember { mutableStateOf(hewan?.jenis ?: "") }
    var tanggalLahir by remember { mutableStateOf(hewan?.tanggalLahir ?: "") }
    var harga by remember { mutableStateOf(hewan?.harga?.toString() ?: "") }
    var status by remember { mutableStateOf(hewan?.status ?: "tersedia") }

    // State untuk DatePicker
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val barnRed = Color(0xFFB71C1C)
    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.75f),
        offset = Offset(2f, 2f),
        blurRadius = 4f
    )

    val glassTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
        cursorColor = Color.White,
        focusedContainerColor = Color.Black.copy(alpha = 0.30f),
        unfocusedContainerColor = Color.Black.copy(alpha = 0.25f)
    )

    // Dialog Pemilih Tanggal
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            tanggalLahir = formatter.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = barnRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_form),
            contentDescription = "Background Form Ternak",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x66000000),
                            Color(0x55000000),
                            Color(0x88000000)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Black.copy(alpha = 0.35f),
                        titleContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = Color.White
                            )
                        }
                    },
                    title = {
                        Text(
                            text = if (isEdit) "Edit Data Ternak" else "Tambah Data Ternak",
                            style = MaterialTheme.typography.titleLarge.copy(shadow = textShadow),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center
            ) {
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
                        .padding(22.dp)
                ) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = {
                            Text(
                                text = "Nama Hewan",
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

                    OutlinedTextField(
                        value = jenis,
                        onValueChange = { jenis = it },
                        label = {
                            Text(
                                text = "Jenis (misal: Sapi, Domba, Kambing)",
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

                    // Input Tanggal Lahir dengan DatePicker
                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text(
                                text = "Tanggal Lahir",
                                style = LocalTextStyle.current.copy(shadow = textShadow),
                                color = Color.White
                            )
                        },
                        placeholder = {
                            Text(
                                text = "Pilih tanggal lahir",
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Pilih Tanggal",
                                    tint = Color.White
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = harga,
                        onValueChange = { input -> harga = input.filter { it.isDigit() } },
                        label = {
                            Text(
                                text = "Harga (Rp)",
                                style = LocalTextStyle.current.copy(shadow = textShadow),
                                color = Color.White
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Status Ketersediaan",
                        style = MaterialTheme.typography.labelLarge.copy(shadow = textShadow),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val statusOptions = listOf("tersedia", "terjual")
                        statusOptions.forEach { option ->
                            val isSelected = status.equals(option, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = { status = option },
                                label = {
                                    Text(
                                        text = option.uppercase(),
                                        style = LocalTextStyle.current.copy(shadow = textShadow),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.Black.copy(alpha = 0.30f),
                                    selectedContainerColor = if (option == "tersedia") Color(0xFF2E7D32) else barnRed
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color.White.copy(alpha = 0.6f),
                                    selectedBorderColor = Color.White
                                )
                            )
                        }
                    }

                    if (state.errorMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = state.errorMessage!!,
                            color = Color(0xFFFFCDD2),
                            style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val hargaInt = harga.toIntOrNull() ?: 0
                            val request = HewanRequest(
                                nama = nama.trim(),
                                jenis = jenis.trim(),
                                tanggalLahir = tanggalLahir.trim(),
                                harga = hargaInt,
                                status = status
                            )
                            if (isEdit) {
                                viewModel.updateHewan(hewan!!.id, request, onSuccess = onNavigateBack)
                            } else {
                                viewModel.createHewan(request, onSuccess = onNavigateBack)
                            }
                        },
                        enabled = !state.isLoading &&
                                nama.isNotBlank() &&
                                jenis.isNotBlank() &&
                                tanggalLahir.isNotBlank() &&
                                harga.isNotBlank(),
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
                                text = if (isEdit) "Perbarui Data" else "Simpan Data",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                style = LocalTextStyle.current.copy(shadow = textShadow)
                            )
                        }
                    }
                }
            }
        }
    }
}