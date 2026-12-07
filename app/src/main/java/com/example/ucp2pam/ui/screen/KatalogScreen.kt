package com.example.ucp2pam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.ui.viewmodel.KatalogViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogScreen(
    viewModel: KatalogViewModel,
    username: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val filtered = state.filteredItems

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Katalog Hewan", style = MaterialTheme.typography.titleLarge)
                        if (username.isNotBlank()) {
                            Text("Halo, $username", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::loadHewan, enabled = !state.isLoading) {
                        Text("Muat Ulang")
                    }
                    TextButton(onClick = onLogout) { Text("Logout") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // SEARCH: memfilter daftar berdasarkan nama atau jenis.
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Cari nama atau jenis hewan") },
                singleLine = true,
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        TextButton(onClick = { viewModel.onQueryChange("") }) { Text("Hapus") }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            // Indikator tipis saat memuat ulang dan data lama masih tampil.
            if (state.isLoading && state.items.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Pesan error (mis. server mati) di atas daftar.
            state.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    // Pertama kali memuat: tampilkan loading di tengah.
                    state.isLoading && state.items.isEmpty() -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    // Gagal memuat dan belum ada data: tawarkan coba lagi.
                    state.errorMessage != null && state.items.isEmpty() -> {
                        Button(
                            onClick = viewModel::loadHewan,
                            modifier = Modifier.align(Alignment.Center)
                        ) { Text("Coba Lagi") }
                    }
                    // Berhasil memuat, tetapi database kosong.
                    state.items.isEmpty() -> {
                        Text(
                            "Belum ada data hewan.",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    // Ada data, tetapi hasil pencarian kosong.
                    filtered.isEmpty() -> {
                        Text(
                            "Tidak ada hasil untuk \"${state.query.trim()}\".",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    // Tampilkan daftar.
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filtered, key = { it.id }) { hewan ->
                                HewanItem(hewan)
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        }
    }
}

/** Satu kartu hewan di daftar. */
@Composable
private fun HewanItem(hewan: Hewan) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                val tersedia = hewan.status.equals("tersedia", ignoreCase = true)
                Text(
                    text = hewan.status.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (tersedia) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Jenis: ${hewan.jenis}", style = MaterialTheme.typography.bodyMedium)
            Text("Harga: ${formatRupiah(hewan.harga)}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Tanggal lahir: ${hewan.tanggalLahir ?: "-"}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** 18000000 -> "Rp 18.000.000" */
private fun formatRupiah(value: Int): String {
    val formatted = NumberFormat.getNumberInstance(Locale("id", "ID")).format(value)
    return "Rp $formatted"
}