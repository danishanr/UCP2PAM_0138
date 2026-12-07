package com.example.ucp2pam.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ucp2pam.ui.screen.KatalogScreen
import com.example.ucp2pam.ui.screen.LoginScreen
import com.example.ucp2pam.ui.viewmodel.LoginViewModel
import com.example.ucp2pam.ui.viewmodel.SessionViewModel
import com.example.ucp2pam.ui.viewmodel.ViewModelFactory
import com.example.ucp2pam.ui.viewmodel.KatalogViewModel

@Composable
fun AppNavHost(factory: ViewModelFactory) {
    val navController = rememberNavController()
    val sessionViewModel: SessionViewModel = viewModel(factory = factory)

    val startDestination by sessionViewModel.startDestination.collectAsState()
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsState()
    val username by sessionViewModel.username.collectAsState()

    // Layar yang sedang tampil (null selama NavHost belum dibuat).
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    // PROTEKSI HALAMAN: jika token hilang saat berada di halaman selain Login
    // (logout, atau token dihapus karena ditolak backend), paksa kembali ke Login
    // dan bersihkan seluruh riwayat layar.
    LaunchedEffect(isLoggedIn, currentRoute) {
        if (isLoggedIn == false && currentRoute != null && currentRoute != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Menunggu penyimpanan terbaca: tampilkan loading singkat.
    val start = startDestination
    if (start == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(navController = navController, startDestination = start) {

        composable(Routes.LOGIN) {
            // ViewModel dibuat per-layar, dan dibuang saat layar Login dikeluarkan dari riwayat.
            val loginViewModel: LoginViewModel = viewModel(factory = factory)
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.KATALOG) {
                        popUpTo(Routes.LOGIN) { inclusive = true }  // Back tidak kembali ke Login
                    }
                },
                modifier = Modifier.systemBarsPadding()
            )
        }

        composable(Routes.KATALOG) {
            // ViewModel dibuat per-layar; data dimuat ulang tiap kali layar ini dibuka baru.
            val katalogViewModel: KatalogViewModel = viewModel(factory = factory)
            KatalogScreen(
                viewModel = katalogViewModel,
                username = username ?: "",
                onLogout = sessionViewModel::logout,
                modifier = Modifier.systemBarsPadding()
            )

        }
    }
}