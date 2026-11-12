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
import com.example.stokku.ui.component.EmptyState
import com.example.stokku.ui.component.ErrorRetry
import com.example.stokku.ui.component.LoadingIndicator
import com.example.stokku.ui.component.SearchField
import com.example.stokku.ui.component.StockStatusBadge
import com.example.stokku.viewmodel.ItemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarangScreen(
    viewModel: ItemViewModel,
    onNavigateAddItem: () -> Unit,
    onNavigateEditItem: (Int) -> Unit
) {
    val items by viewModel.items.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Barang") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateAddItem) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Barang")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            SearchField(
                query = searchQuery,
                onQueryChanged = { query ->
                    searchQuery = query
                    viewModel.loadItems(search = query)
                },
                placeholder = "Cari nama/SKU barang..."
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> LoadingIndicator()
                    errorMessage != null -> ErrorRetry(message = errorMessage!!) { viewModel.loadItems() }
                    items.isEmpty() -> EmptyState("Tidak ada barang ditemukan")
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(items) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(item.name, style = MaterialTheme.typography.titleLarge)
                                            StockStatusBadge(status = item.stockStatus)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("SKU: ${item.sku} | Kategori: ${item.categoryName ?: "-"}")
                                        Text("Stok: ${item.stock} ${item.unit} (Min: ${item.minStock})")
                                        Text("Harga Jual: Rp ${item.price}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
