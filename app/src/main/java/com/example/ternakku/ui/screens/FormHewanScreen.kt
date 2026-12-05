package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    existingHewan: Hewan?,
    viewModel: HewanViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = existingHewan != null

    var nama by remember { mutableStateOf(existingHewan?.nama ?: "") }
    var jenis by remember { mutableStateOf(existingHewan?.jenis ?: "") }
    var tanggalLahir by remember { mutableStateOf(existingHewan?.tanggalLahir ?: "") }
    var harga by remember { mutableStateOf(existingHewan?.harga?.toString() ?: "") }
    var status by remember { mutableStateOf(existingHewan?.status ?: "tersedia") }
    var localError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan Ternak" else "Tambah Hewan Ternak") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Hewan *") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis (misal: Sapi, Kambing) *") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal Lahir (YYYY-MM-DD, opsional)") },
                placeholder = { Text("2025-05-20") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga (Rp) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status Ketersediaan:", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("tersedia", "terjual").forEach { option ->
                    FilterChip(
                        selected = status == option,
                        onClick = { status = option },
                        label = { Text(option.uppercase()) }
                    )
                }
            }

            (localError ?: state.errorMessage)?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val hargaInt = harga.toIntOrNull()
                    if (nama.isBlank() || jenis.isBlank() || hargaInt == null) {
                        localError = "Nama, jenis, dan harga (angka) wajib diisi"
                        return@Button
                    }
                    localError = null
                    val req = HewanRequest(
                        nama = nama.trim(),
                        jenis = jenis.trim(),
                        tanggalLahir = tanggalLahir.trim().ifEmpty { null },
                        harga = hargaInt,
                        status = status
                    )
                    if (isEdit) {
                        viewModel.updateHewan(existingHewan!!.id, req, onBack)
                    } else {
                        viewModel.createHewan(req, onBack)
                    }
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (state.isLoading) "Menyimpan..." else "Simpan Data")
            }
        }
    }
}