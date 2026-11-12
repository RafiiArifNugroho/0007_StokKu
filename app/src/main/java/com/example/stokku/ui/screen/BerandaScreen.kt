package com.example.stokku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.stokku.ui.component.EmptyState
import com.example.stokku.ui.component.ErrorRetry
import com.example.stokku.ui.component.LoadingIndicator
import com.example.stokku.ui.component.StockStatusBadge
import com.example.stokku.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    viewModel: DashboardViewModel,
    onNavigateCategories: () -> Unit,
    onNavigateSuppliers: () -> Unit
) {
    val dashboardData by viewModel.dashboardData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Beranda StokKu") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                isLoading -> LoadingIndicator()
                errorMessage != null -> ErrorRetry(message = errorMessage!!) { viewModel.loadDashboard() }
                dashboardData == null -> EmptyState("Memuat data dashboard...")
                else -> {
                    val summary = dashboardData!!.summary
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Summary Cards Section
                        item {
                            Text("Ringkasan Stok", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Card(modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Total Barang", style = MaterialTheme.typography.bodyMedium)
                                        Text("${summary.totalItems}", style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                                Card(modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Stok Menipis", style = MaterialTheme.typography.bodyMedium)
                                        Text("${summary.stockLow}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                                Card(modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Stok Habis", style = MaterialTheme.typography.bodyMedium)
                                        Text("${summary.stockOutOfStock}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Card(modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Kategori", style = MaterialTheme.typography.bodyMedium)
                                        Text("${summary.totalCategories}", style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                                Card(modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Supplier", style = MaterialTheme.typography.bodyMedium)
                                        Text("${summary.totalSuppliers}", style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                                Card(modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Stok Aman", style = MaterialTheme.typography.bodyMedium)
                                        Text("${summary.stockSafe}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }

                        // Critical Stock Section
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Status Stok Kritis (Menipis / Habis)", style = MaterialTheme.typography.titleLarge)
                        }

                        val lowItems = dashboardData!!.lowStockItems ?: emptyList()
                        if (lowItems.isEmpty()) {
                            item {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        "Semua stok barang dalam kondisi aman.",
                                        modifier = Modifier.padding(16.dp),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        } else {
                            items(lowItems) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                                            Text("Stok: ${item.stock} ${item.unit} (Min: ${item.minStock})")
                                        }
                                        StockStatusBadge(status = item.stockStatus)
                                    }
                                }
                            }
                        }

                        // Recent Stock Ins Section
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("5 Transaksi Stok Masuk Terbaru", style = MaterialTheme.typography.titleLarge)
                        }
                        val recentIns = dashboardData!!.recentStockIns ?: emptyList()
                        if (recentIns.isEmpty()) {
                            item {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Text("Belum ada transaksi masuk.", modifier = Modifier.padding(16.dp))
                                }
                            }
                        } else {
                            items(recentIns) { si ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(si.itemName ?: "Barang #${si.itemId}", style = MaterialTheme.typography.titleMedium)
                                        Text("Masuk: +${si.quantity} ${si.unit ?: ""} | Tanggal: ${si.date}")
                                        if (!si.note.isNullOrBlank()) Text("Catatan: ${si.note}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        // Recent Stock Outs Section
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("5 Transaksi Stok Keluar Terbaru", style = MaterialTheme.typography.titleLarge)
                        }
                        val recentOuts = dashboardData!!.recentStockOuts ?: emptyList()
                        if (recentOuts.isEmpty()) {
                            item {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Text("Belum ada transaksi keluar.", modifier = Modifier.padding(16.dp))
                                }
                            }
                        } else {
                            items(recentOuts) { so ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(so.itemName ?: "Barang #${so.itemId}", style = MaterialTheme.typography.titleMedium)
                                        Text("Keluar: -${so.quantity} ${so.unit ?: ""} (${so.purpose ?: "-"}) | Tgl: ${so.date}")
                                        if (!so.note.isNullOrBlank()) Text("Catatan: ${so.note}", style = MaterialTheme.typography.bodySmall)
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
