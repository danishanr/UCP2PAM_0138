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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.ui.viewmodel.KatalogViewModel
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.material.icons.filled.Search

@Composable
fun KatalogScreen(
    viewModel: KatalogViewModel,
    username: String,
    onLogout: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // State layar dari ViewModel. Setiap berubah, tampilan otomatis digambar ulang.
    val state by viewModel.uiState.collectAsState()
    val filtered = state.filteredItems

    val snackbarHostState = remember { SnackbarHostState() }
    // Hewan yang menunggu konfirmasi hapus (null = dialog tertutup).
    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }

    // Tampilkan pesan singkat (hasil simpan/hapus) di Snackbar, lalu kosongkan.
    LaunchedEffect(state.infoMessage) {
        state.infoMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    // Dialog konfirmasi hapus: muncul hanya jika hewanToDelete terisi.
    hewanToDelete?.let { hewan ->
        AlertDialog(
            onDismissRequest = { hewanToDelete = null },
            title = { Text("Hapus hewan?") },
            text = { Text("Data \"${hewan.nama}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteHewan(hewan.id)
                    hewanToDelete = null
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { hewanToDelete = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // CREATE: tombol melayang untuk membuka form kosong.
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Header: sapaan + judul di kiri, ikon muat ulang dan keluar di kanan.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Halo, $username", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Katalog Hewan",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = viewModel::loadHewan, enabled = !state.isLoading) {
                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Keluar")
                }
            }

            // SEARCH: mengubah query di ViewModel, daftar difilter otomatis (nama/jenis).
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Cari nama atau jenis hewan") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Pesan error saat memuat daftar (mis. server mati).
            state.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            // Area isi: dipilih berdasarkan kondisi (loading, error, kosong, atau daftar).
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                when {
                    // Pertama kali memuat dan belum ada data: tampilkan loading.
                    state.isLoading && state.items.isEmpty() ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center))

                    // Gagal memuat dan belum ada data: tawarkan coba lagi.
                    state.errorMessage != null && state.items.isEmpty() ->
                        Button(
                            onClick = viewModel::loadHewan,
                            modifier = Modifier.align(Alignment.Center)
                        ) { Text("Coba Lagi") }

                    // Daftar kosong (belum ada data, atau search tidak menemukan apa pun).
                    filtered.isEmpty() ->
                        Text(
                            text = if (state.items.isEmpty()) "Belum ada data hewan."
                            else "Tidak ada hasil pencarian.",
                            modifier = Modifier.align(Alignment.Center)
                        )

                    // Ada data: tampilkan sebagai daftar kartu.
                    else ->
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                            item { Spacer(Modifier.height(88.dp)) }
                        }
                }
            }
        }
    }
}

/** Satu kartu hewan: nama + status, detail, harga, dan ikon ubah/hapus. */
@Composable
private fun HewanItem(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tersedia = hewan.status.equals("tersedia", ignoreCase = true)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 4.dp)) {
            // Baris atas: nama di kiri, pil status di kanan.
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                // Pil status: hijau muda = tersedia, amber muda = terjual.
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (tersedia) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = hewan.status.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "${hewan.jenis} • lahir ${hewan.tanggalLahir ?: "-"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Baris bawah: harga di kiri, ikon ubah dan hapus di kanan.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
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