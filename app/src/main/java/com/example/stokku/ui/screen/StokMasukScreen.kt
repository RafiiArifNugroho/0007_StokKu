package com.example.stokku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.stokku.data.model.StockInRequest
import com.example.stokku.ui.component.*
import com.example.stokku.viewmodel.StockInViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StokMasukScreen(
    viewModel: StockInViewModel,
    onNavigateUp: () -> Unit
) {
    val stockIns by viewModel.stockIns.collectAsState()
    val items by viewModel.items.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedItemId by remember { mutableStateOf<Int?>(null) }
    var quantityStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            StokKuTopAppBar(title = "Barang Masuk", canNavigateBack = true, onNavigateUp = onNavigateUp)
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Barang Masuk")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                isLoading -> LoadingIndicator()
                errorMessage != null -> ErrorRetry(message = errorMessage!!) { viewModel.loadStockIns() }
                stockIns.isEmpty() -> EmptyState("Belum ada riwayat barang masuk")
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(stockIns) { si ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                    Text(si.itemName ?: "Barang #${si.itemId ?: '-'}", style = MaterialTheme.typography.titleLarge)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Jumlah: ${si.quantity ?: 0.0} ${si.unit ?: ""}")
                                    Text("Tanggal: ${si.date ?: "-"}")
                                    if (!si.note.isNullOrBlank()) Text("Catatan: ${si.note}")
                                    Text("Oleh: ${si.userName ?: "-"}")
                                }
                            }
                        }
                    }
                }
            }

            if (showAddDialog) {
                var expanded by remember { mutableStateOf(false) }
                val selectedItemName = items.find { it.id == selectedItemId }?.name ?: "Pilih Barang"

                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Catat Barang Masuk") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedItemName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Barang") },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    items.forEach { item ->
                                        DropdownMenuItem(
                                            text = { Text(item.name) },
                                            onClick = {
                                                selectedItemId = item.id
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = quantityStr,
                                onValueChange = { quantityStr = it },
                                label = { Text("Jumlah") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text("Catatan (Opsional)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val qty = quantityStr.toDoubleOrNull()
                            if (selectedItemId != null && qty != null && qty > 0) {
                                val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                viewModel.addStockIn(
                                    StockInRequest(selectedItemId!!, qty, currentDate, note)
                                ) {
                                    showAddDialog = false
                                    selectedItemId = null
                                    quantityStr = ""
                                    note = ""
                                }
                            }
                        }) {
                            Text("Simpan")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("Batal")
                        }
                    }
                )
            }
        }
    }
}
