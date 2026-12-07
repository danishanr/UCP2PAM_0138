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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.ui.screen.FormScreen
import com.example.ucp2pam.ui.screen.KatalogScreen
import com.example.ucp2pam.ui.screen.LoginScreen
import com.example.ucp2pam.ui.viewmodel.FormViewModel
import com.example.ucp2pam.ui.viewmodel.KatalogViewModel
import com.example.ucp2pam.ui.viewmodel.LoginViewModel
import com.example.ucp2pam.ui.viewmodel.SessionViewModel
import com.example.ucp2pam.ui.viewmodel.ViewModelFactory

// Kunci pesan hasil yang dikirim dari form ke layar Katalog.
private const val KEY_RESULT_MESSAGE = "result_message"

@Composable
fun AppNavHost(factory: ViewModelFactory) {
    val navController = rememberNavController()
    val sessionViewModel: SessionViewModel = viewModel(factory = factory)

    val startDestination by sessionViewModel.startDestination.collectAsState()
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsState()
    val username by sessionViewModel.username.collectAsState()

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    // PROTEKSI HALAMAN: token hilang di halaman selain Login -> paksa ke Login.
    LaunchedEffect(isLoggedIn, currentRoute) {
        if (isLoggedIn == false && currentRoute != null && currentRoute != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val start = startDestination
    if (start == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(navController = navController, startDestination = start) {

        composable(Routes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(factory = factory)
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.KATALOG) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                modifier = Modifier.systemBarsPadding()
            )
        }

        composable(Routes.KATALOG) { backStackEntry ->
            val katalogViewModel: KatalogViewModel = viewModel(factory = factory)

            // Pesan hasil dari form (Tambah/Ubah). Jika ada: muat ulang data, tampilkan pesan.
            val resultMessage by backStackEntry.savedStateHandle
                .getStateFlow<String?>(KEY_RESULT_MESSAGE, null)
                .collectAsState()

            LaunchedEffect(resultMessage) {
                resultMessage?.let { message ->
                    katalogViewModel.loadHewan()
                    katalogViewModel.showMessage(message)
                    backStackEntry.savedStateHandle[KEY_RESULT_MESSAGE] = null
                }
            }

            KatalogScreen(
                viewModel = katalogViewModel,
                username = username ?: "",
                onLogout = sessionViewModel::logout,
                onAdd = { navController.navigate(Routes.form()) },
                onEdit = { id -> navController.navigate(Routes.form(id)) },
                modifier = Modifier.systemBarsPadding()
            )
        }

        composable(
            route = Routes.FORM,
            arguments = listOf(
                navArgument(Routes.ARG_ID) {
                    type = NavType.IntType
                    defaultValue = Routes.NEW_ID
                }
            )
        ) {
            val formViewModel: FormViewModel = viewModel(factory = factory)
            FormScreen(
                viewModel = formViewModel,
                onBack = { navController.popBackStack() },
                onSaved = { message ->
                    // Kirim pesan ke Katalog, lalu kembali.
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KEY_RESULT_MESSAGE, message)
                    navController.popBackStack()
                },
                modifier = Modifier.systemBarsPadding()
            )
        }
    }
}