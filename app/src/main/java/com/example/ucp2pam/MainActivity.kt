package com.example.ucp2pam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.data.AppContainer
import com.example.ucp2pam.ui.screen.LoginScreen
import com.example.ucp2pam.ui.theme.UCP2PAMTheme
import com.example.ucp2pam.ui.viewmodel.LoginViewModel
import com.example.ucp2pam.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = AppContainer(applicationContext)
        val factory = ViewModelFactory(container)

        setContent {
            UCP2PAMTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val loginViewModel: LoginViewModel = viewModel(factory = factory)

                    // SEMENTARA: penanda login. Diganti Navigation Compose di Tahap 6.
                    var loggedIn by remember { mutableStateOf(false) }

                    if (loggedIn) {
                        Text("Login berhasil. Katalog dibuat di tahap berikutnya.",
                            modifier = Modifier.padding(innerPadding))
                    } else {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onLoginSuccess = { loggedIn = true },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}