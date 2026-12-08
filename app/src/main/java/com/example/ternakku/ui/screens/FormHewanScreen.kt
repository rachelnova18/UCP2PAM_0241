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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Layar form untuk menambah data ternak baru atau mengedit data yang sudah ada
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    viewModel: HewanViewModel,
    hewan: Hewan?,
    onNavigateBack: () -> Unit
) {
    // Mengamati state UI (loading & error) dari HewanViewModel
    val state by viewModel.uiState.collectAsState()

    // Menentukan mode layar: true = mode Edit, false = mode Tambah
    val isEdit = hewan != null

    // State input form (otomatis terisi data lama jika dalam mode Edit)
    var nama by remember { mutableStateOf(hewan?.nama ?: "") }
    var jenis by remember { mutableStateOf(hewan?.jenis ?: "") }
    var tanggalLahir by remember { mutableStateOf(hewan?.tanggalLahir ?: "") }
    var harga by remember { mutableStateOf(hewan?.harga?.toString() ?: "") }
    var status by remember { mutableStateOf(hewan?.status ?: "tersedia") }

    // State DatePicker dengan validasi agar tidak bisa memilih tanggal masa depan
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                // Hanya izinkan tanggal hari ini ke belakang
                return utcTimeMillis <= System.currentTimeMillis()
            }

            override fun isSelectableYear(year: Int): Boolean {
                // Hanya izinkan tahun sekarang ke belakang
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                return year <= currentYear
            }
        }
    )

    // Warna tema utama (merah bata) dan bayangan teks agar kontras dengan background
    val barnRed = Color(0xFFB71C1C)
    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.75f),
        offset = Offset(2f, 2f),
        blurRadius = 4f
    )

    // Gaya warna transparan (glassmorphism) untuk semua OutlinedTextField
    val glassTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
        cursorColor = Color.White,
        focusedContainerColor = Color.Black.copy(alpha = 0.30f),
        unfocusedContainerColor = Color.Black.copy(alpha = 0.25f)
    )

    // Dialog kalender untuk memilih tanggal lahir & memformatnya ke format backend (YYYY-MM-DD)
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Konversi milidetik tanggal terpilih ke string "yyyy-MM-dd" (zona UTC)
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            tanggalLahir = formatter.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.btn_pilih),
                        color = barnRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(id = R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Gambar latar belakang layar Form
        Image(
            painter = painterResource(id = R.drawable.bg_form),
            contentDescription = stringResource(id = R.string.desc_bg_form),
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
                            Color(0x66000000),
                            Color(0x55000000),
                            Color(0x88000000)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            // Header atas: tombol kembali dan judul dinamis (Edit / Tambah Data Ternak)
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
                                contentDescription = stringResource(id = R.string.desc_kembali),
                                tint = Color.White
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(
                                id = if (isEdit) R.string.title_edit_ternak else R.string.title_tambah_ternak
                            ),
                            style = MaterialTheme.typography.titleLarge.copy(shadow = textShadow),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                )
            }
        ) { paddingValues ->
            // Kontainer form yang dapat di-scroll secara vertikal
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center
            ) {
                // Kartu form bergaya transparan (glassmorphism)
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
                    // Input Nama Hewan
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = {
                            Text(
                                text = stringResource(id = R.string.label_nama_hewan),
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

                    // Input Jenis Hewan (validasi: hanya menerima huruf dan spasi, tanpa angka)
                    OutlinedTextField(
                        value = jenis,
                        onValueChange = { input ->
                            jenis = input.filter { it.isLetter() || it.isWhitespace() }
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.label_jenis_hewan),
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

                    // Input Tanggal Lahir (readOnly, diisi melalui ikon kalender DatePicker)
                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text(
                                text = stringResource(id = R.string.label_tanggal_lahir),
                                style = LocalTextStyle.current.copy(shadow = textShadow),
                                color = Color.White
                            )
                        },
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.placeholder_tanggal_lahir),
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = stringResource(id = R.string.desc_pilih_tanggal),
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

                    // Input Harga (keyboard angka & filter hanya menerima digit)
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { input -> harga = input.filter { it.isDigit() } },
                        label = {
                            Text(
                                text = stringResource(id = R.string.label_harga),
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

                    // Label pilihan Status Ketersediaan
                    Text(
                        text = stringResource(id = R.string.label_status_ketersediaan),
                        style = MaterialTheme.typography.labelLarge.copy(shadow = textShadow),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Chip pilihan status: "tersedia" (hijau) atau "terjual" (merah)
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

                    // Menampilkan pesan error dari backend jika proses simpan/edit gagal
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

                    // Tombol Simpan / Perbarui Data (aktif jika tidak loading, semua field terisi, & harga > 0)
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
                            // Panggil updateHewan jika mode Edit, atau createHewan jika mode Tambah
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
                                harga.isNotBlank() &&
                                (harga.toIntOrNull() ?: 0) > 0,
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
                                text = stringResource(
                                    id = if (isEdit) R.string.btn_perbarui_data else R.string.btn_simpan_data
                                ),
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