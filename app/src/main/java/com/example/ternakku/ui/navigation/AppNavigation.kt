package com.example.ternakku.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.TernakRepository
import com.example.ternakku.ui.screens.*
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow

// Pusat pengatur navigasi (perpindahan layar) seluruh aplikasi TernakKU
@Composable
fun AppNavigation(repository: TernakRepository) {
// Pengendali navigasi antar layar
    val navController = rememberNavController()

    // Inisialisasi ViewModel agar tetap hidup selama perpindahan layar
    val authViewModel = remember { AuthViewModel(repository) }
    val hewanViewModel = remember { HewanViewModel(repository) }

    // Menyimpan data hewan yang dipilih untuk mode Edit (null = mode Tambah)
    var selectedHewan by remember { mutableStateOf<Hewan?>(null) }

    // Menentukan layar awal: langsung ke Home jika sudah login, atau Login jika belum
    val startDestination = if (repository.isLoggedIn()) "home" else "login"

    // Wadah peta rute (NavHost) untuk semua layar aplikasi
    NavHost(navController = navController, startDestination = startDestination) {
        // Rute Halaman Login
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    // Pindah ke Home dan hapus Login dari riwayat back stack
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        // Rute Halaman Register
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onBackToLogin = { navController.popBackStack() }
            )
        }
        // Rute Halaman Utama (Daftar Hewan Ternak)
        composable("home") {
            HomeScreen(
                username = repository.getUsername(),
                viewModel = hewanViewModel,
                onNavigateToAdd = {
                    selectedHewan = null // Kosongkan state untuk mode Tambah
                    navController.navigate("form")
                },
                onNavigateToEdit = { hewan ->
                    selectedHewan = hewan // Isi state dengan data hewan yang dipilih
                    navController.navigate("form")
                },
                onLogout = {
                    repository.logout() // Hapus sesi token & kembali ke Login
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        // Rute Halaman Form Tambah / Edit Hewan
        composable("form") {
            FormHewanScreen(
                hewan = selectedHewan,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() } // Kembali ke Home
            )
        }
    }
}