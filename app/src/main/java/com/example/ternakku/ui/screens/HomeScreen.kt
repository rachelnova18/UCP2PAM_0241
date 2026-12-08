package com.example.ternakku.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.viewmodel.HewanViewModel

// Layar utama untuk menampilkan daftar katalog hewan ternak, pencarian, dan aksi CRUD
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HewanViewModel,
    username: String,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (Hewan) -> Unit,
    onLogout: () -> Unit
) {
    // Mengamati state UI (daftar hewan, query pencarian, loading) dari HewanViewModel
    val state by viewModel.uiState.collectAsState()

    // Menyimpan sementara data hewan yang akan dihapus untuk memicu dialog konfirmasi
    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }

    // Warna tema utama (merah bata) dan bayangan teks agar kontras dengan background
    val barnRed = Color(0xFFB71C1C)
    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.75f),
        offset = Offset(2f, 2f),
        blurRadius = 4f
    )

    // Otomatis memuat data hewan terbaru dari backend saat layar Home pertama kali dibuka
    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Gambar latar belakang layar Home
        Image(
            painter = painterResource(id = R.drawable.bg_home),
            contentDescription = stringResource(id = R.string.desc_bg_home),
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
                            Color(0x77000000),
                            Color(0x55000000),
                            Color(0x88000000)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            // Header atas: judul aplikasi, sapaan username, dan tombol Logout
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Black.copy(alpha = 0.35f),
                        titleContentColor = Color.White
                    ),
                    title = {
                        Column {
                            Text(
                                text = stringResource(id = R.string.title_katalog_ternakku),
                                style = MaterialTheme.typography.titleLarge.copy(shadow = textShadow),
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(id = R.string.greeting_halo, username),
                                style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    },
                    actions = {
                        // Tombol keluar akun (Logout)
                        IconButton(onClick = onLogout) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = stringResource(id = R.string.desc_logout),
                                tint = Color.White
                            )
                        }
                    }
                )
            },
            // Tombol melayang (+) di kanan bawah untuk membuka form Tambah Hewan
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onNavigateToAdd,
                    containerColor = barnRed,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(id = R.string.desc_tambah_hewan)
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Kolom pencarian real-time berdasarkan nama, jenis, atau status hewan
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.placeholder_cari_hewan),
                            style = LocalTextStyle.current.copy(shadow = textShadow),
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(id = R.string.desc_cari),
                            tint = Color.White
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.65f),
                        cursorColor = Color.White,
                        focusedContainerColor = Color.Black.copy(alpha = 0.35f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Kondisi konten utama: Loading, Data Kosong, atau Daftar Kartu Hewan
                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                } else if (state.filteredHewan.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(id = R.string.msg_data_kosong),
                            style = MaterialTheme.typography.bodyLarge.copy(shadow = textShadow),
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    // Daftar hewan yang dapat di-scroll (LazyColumn)
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(state.filteredHewan, key = { it.id }) { hewan ->
                            HewanGlassCard(
                                hewan = hewan,
                                barnRed = barnRed,
                                textShadow = textShadow,
                                onEdit = { onNavigateToEdit(hewan) },
                                onDelete = { hewanToDelete = hewan }
                            )
                        }
                    }
                }
            }
        }

        // Dialog konfirmasi sebelum menghapus data hewan dari backend
        if (hewanToDelete != null) {
            AlertDialog(
                onDismissRequest = { hewanToDelete = null },
                title = { Text(text = stringResource(id = R.string.dialog_title_hapus)) },
                text = {
                    Text(
                        text = stringResource(
                            id = R.string.dialog_msg_hapus,
                            hewanToDelete?.nama ?: ""
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            hewanToDelete?.let { viewModel.deleteHewan(it.id) }
                            hewanToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = barnRed)
                    ) {
                        Text(
                            text = stringResource(id = R.string.btn_hapus),
                            color = Color.White
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { hewanToDelete = null }) {
                        Text(text = stringResource(id = R.string.btn_batal))
                    }
                }
            )
        }
    }
}

// Komponen kartu untuk menampilkan detail 1 data hewan bergaya glassmorphism
@Composable
private fun HewanGlassCard(
    hewan: Hewan,
    barnRed: Color,
    textShadow: Shadow,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // Mengecek status hewan untuk menentukan warna badge (hijau = tersedia, merah = terjual)
    val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Informasi detail hewan (nama, jenis, harga, tanggal lahir, status)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.titleMedium.copy(shadow = textShadow),
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.format_jenis, hewan.jenis),
                style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
                color = Color.White.copy(alpha = 0.95f)
            )
            Text(
                text = stringResource(id = R.string.format_harga, hewan.harga),
                style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
                color = Color.White.copy(alpha = 0.95f)
            )
            Text(
                text = stringResource(id = R.string.format_lahir, hewan.tanggalLahir ?: "-"),
                style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Badge status ketersediaan
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isTersedia) Color(0xFF2E7D32).copy(alpha = 0.9f)
                        else barnRed.copy(alpha = 0.9f)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = hewan.status.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(shadow = textShadow),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Tombol aksi Edit dan Hapus
        Row {
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(id = R.string.desc_edit),
                    tint = Color.White
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(id = R.string.btn_hapus),
                    tint = Color(0xFFFF8A80)
                )
            }
        }
    }
}