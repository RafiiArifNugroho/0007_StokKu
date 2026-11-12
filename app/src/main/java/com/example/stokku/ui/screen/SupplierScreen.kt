package com.example.stokku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.stokku.StokKuApp
import com.example.stokku.ui.component.*
import com.example.stokku.viewmodel.SupplierViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierScreen(
    viewModel: SupplierViewModel,
    onNavigateUp: () -> Unit
) {
    val suppliers by viewModel.suppliers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val context = LocalContext.current
    val tokenManager = remember { (context.applicationContext as StokKuApp).container.tokenManager }
    val userRole by tokenManager.userRoleFlow.collectAsState(initial = "staf")
    val isAdmin = userRole == "admin"

    var showAddDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    var deleteId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            StokKuTopAppBar(title = "Kelola Supplier", canNavigateBack = true, onNavigateUp = onNavigateUp)
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Supplier")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                isLoading -> LoadingIndicator()
                errorMessage != null -> ErrorRetry(message = errorMessage!!) { viewModel.loadSuppliers() }
                suppliers.isEmpty() -> EmptyState("Belum ada supplier")
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(suppliers) { sup ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sup.name, style = MaterialTheme.typography.titleLarge)
                                        Text("Telp: ${sup.phone}")
                                        if (!sup.email.isNullOrBlank()) Text("Email: ${sup.email}")
                                        if (!sup.address.isNullOrBlank()) Text("Alamat: ${sup.address}")
                                    }
                                    if (isAdmin) {
                                        IconButton(onClick = { deleteId = sup.id }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus Supplier")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showAddDialog && isAdmin) {
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Tambah Supplier") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Supplier") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telepon") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth())
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (name.isNotBlank() && phone.isNotBlank()) {
                                viewModel.addSupplier(name, phone, email, address) {
                                    showAddDialog = false
                                    name = ""
                                    phone = ""
                                    email = ""
                                    address = ""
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

            if (deleteId != null && isAdmin) {
                ConfirmDeleteDialog(
                    onConfirm = {
                        viewModel.deleteSupplier(deleteId!!)
                        deleteId = null
                    },
                    onDismiss = { deleteId = null }
                )
            }
        }
    }
}
