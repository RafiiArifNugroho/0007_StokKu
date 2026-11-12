package com.example.stokku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.stokku.ui.component.*
import com.example.stokku.util.FormatUtils
import com.example.stokku.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanScreen(viewModel: ReportViewModel) {
    val reportResponse by viewModel.reportResponse.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var selectedType by remember { mutableStateOf("stock") }

    LaunchedEffect(selectedType) {
        viewModel.loadReport(selectedType)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan StokKu") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(selected = selectedType == "stock", onClick = { selectedType = "stock" }, label = { Text("Stok") })
                FilterChip(selected = selectedType == "stock-in", onClick = { selectedType = "stock-in" }, label = { Text("Masuk") })
                FilterChip(selected = selectedType == "stock-out", onClick = { selectedType = "stock-out" }, label = { Text("Keluar") })
                FilterChip(selected = selectedType == "valuation", onClick = { selectedType = "valuation" }, label = { Text("Valuasi") })
            }

            Button(
                onClick = { viewModel.exportCurrentReport() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text("Ekspor ke CSV")
            }

            if (successMessage != null) {
                Text(
                    text = successMessage!!,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> LoadingIndicator()
                    errorMessage != null -> ErrorRetry(message = errorMessage!!) { viewModel.loadReport(selectedType) }
                    reportResponse == null || reportResponse!!.items.isEmpty() -> EmptyState("Tidak ada data laporan")
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(reportResponse!!.items) { item ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                        Text(item.displayName, style = MaterialTheme.typography.titleLarge)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (selectedType == "stock" || selectedType == "valuation") {
                                            Text("Stok: ${FormatUtils.formatQuantity(item.stock ?: 0.0)} ${item.unit ?: ""}")
                                            if (selectedType == "valuation") {
                                                val totalVal = item.totalValue ?: ((item.stock ?: 0.0) * (item.price ?: 0.0))
                                                Text("Total Nilai: ${FormatUtils.formatRupiah(totalVal)}")
                                            }
                                        } else {
                                            Text("Jumlah: ${FormatUtils.formatQuantity(item.quantity ?: 0.0)} ${item.unit ?: ""}")
                                            Text("Tanggal: ${FormatUtils.formatDate(item.date)}")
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
}
