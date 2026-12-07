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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val filtered = state.filteredItems

    val snackbarHostState = remember { SnackbarHostState() }
    // Hewan yang sedang menunggu konfirmasi hapus (null = dialog tertutup).
    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }

    // Tampilkan pesan singkat (hasil simpan/hapus), lalu kosongkan.
    LaunchedEffect(state.infoMessage) {
        state.infoMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    // Dialog konfirmasi hapus.
    hewanToDelete?.let { hewan ->
        AlertDialog(
            onDismissRequest = { hewanToDelete = null },
            title = { Text("Hapus hewan?") },
            text = { Text("Data \"${hewan.nama}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteHewan(hewan.id)
                    hewanToDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { hewanToDelete = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
        },
        floatingActionButton = {
            // CREATE: buka form kosong.
            FloatingActionButton(onClick = onAdd) {
                Text("+ Tambah", modifier = Modifier.padding(horizontal = 16.dp))
            }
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

            // Indikator tipis saat memuat ulang / menghapus dan data lama masih tampil.
            if (state.isLoading && state.items.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Pesan error saat memuat daftar (mis. server mati).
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
                    state.isLoading && state.items.isEmpty() -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    state.errorMessage != null && state.items.isEmpty() -> {
                        Button(
                            onClick = viewModel::loadHewan,
                            modifier = Modifier.align(Alignment.Center)
                        ) { Text("Coba Lagi") }
                    }
                    state.items.isEmpty() -> {
                        Text(
                            "Belum ada data hewan. Tekan \"+ Tambah\" untuk menambah.",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    filtered.isEmpty() -> {
                        Text(
                            "Tidak ada hasil untuk \"${state.query.trim()}\".",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filtered, key = { it.id }) { hewan ->
                                HewanItem(
                                    hewan = hewan,
                                    onEdit = { onEdit(hewan.id) },
                                    onDelete = { hewanToDelete = hewan }
                                )
                            }
                            // Ruang kosong agar kartu terakhir tidak tertutup tombol Tambah.
                            item { Spacer(modifier = Modifier.height(88.dp)) }
                        }
                    }
                }
            }
        }
    }
}

/** Satu kartu hewan dengan tombol Ubah dan Hapus. */
@Composable
private fun HewanItem(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) { Text("Ubah") }
                TextButton(onClick = onDelete) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

/** 18000000 -> "Rp 18.000.000" */
private fun formatRupiah(value: Int): String {
    val formatted = NumberFormat.getNumberInstance(Locale("id", "ID")).format(value)
    return "Rp $formatted"
}