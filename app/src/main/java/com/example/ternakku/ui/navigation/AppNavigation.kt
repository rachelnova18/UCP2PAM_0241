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
@Composable
fun AppNavigation(repository: TernakRepository) {
    val navController = rememberNavController()
    val authViewModel = remember { AuthViewModel(repository) }
    val hewanViewModel = remember { HewanViewModel(repository) }
    var selectedHewan by remember { mutableStateOf<Hewan?>(null) }

    val startDestination = if (repository.isLoggedIn()) "home" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable("home") {
            HomeScreen(
                username = repository.getUsername(),
                viewModel = hewanViewModel,
                onNavigateToAdd = {
                    selectedHewan = null
                    navController.navigate("form")
                },
                onNavigateToEdit = { hewan ->
                    selectedHewan = hewan
                    navController.navigate("form")
                },
                onLogout = {
                    repository.logout()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        composable("form") {
            FormHewanScreen(
                hewan = selectedHewan,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}