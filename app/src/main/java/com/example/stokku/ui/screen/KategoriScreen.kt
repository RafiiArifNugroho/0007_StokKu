package com.example.stokku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.stokku.StokKuApp
import com.example.stokku.data.model.Category
import com.example.stokku.ui.component.*
import com.example.stokku.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriScreen(
    viewModel: CategoryViewModel,
    onNavigateUp: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val context = LocalContext.current
    val tokenManager = remember { (context.applicationContext as StokKuApp).container.tokenManager }
    val userRole by tokenManager.userRoleFlow.collectAsState(initial = "staf")
    val isAdmin = userRole == "admin"

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    var addNameInput by remember { mutableStateOf("") }
    var addDescInput by remember { mutableStateOf("") }

    var editNameInput by remember { mutableStateOf("") }
    var editDescInput by remember { mutableStateOf("") }

    var deleteId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            StokKuTopAppBar(title = "Kelola Kategori", canNavigateBack = true, onNavigateUp = onNavigateUp)
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = {
                    addNameInput = ""
                    addDescInput = ""
                    showAddDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                isLoading -> LoadingIndicator()
                errorMessage != null -> ErrorRetry(message = errorMessage!!) { viewModel.loadCategories() }
                categories.isEmpty() -> EmptyState("Belum ada kategori")
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { cat ->
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cat.name, style = MaterialTheme.typography.titleLarge)
                                        if (!cat.description.isNullOrBlank()) {
                                            Text(cat.description!!)
                                        }
                                    }
                                    if (isAdmin) {
                                        Row {
                                            IconButton(onClick = {
                                                selectedCategory = cat
                                                editNameInput = cat.name
                                                editDescInput = cat.description ?: ""
                                                showEditDialog = true
                                            }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Ubah Kategori")
                                            }
                                            IconButton(onClick = { deleteId = cat.id }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus Kategori")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Add Dialog
            if (showAddDialog && isAdmin) {
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Tambah Kategori") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = addNameInput,
                                onValueChange = { addNameInput = it },
                                label = { Text("Nama Kategori") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = addDescInput,
                                onValueChange = { addDescInput = it },
                                label = { Text("Deskripsi (Opsional)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (addNameInput.isNotBlank()) {
                                viewModel.addCategory(addNameInput, addDescInput) {
                                    showAddDialog = false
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

            // Edit Dialog
            if (showEditDialog && isAdmin && selectedCategory != null) {
                AlertDialog(
                    onDismissRequest = { showEditDialog = false },
                    title = { Text("Ubah Kategori") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = editNameInput,
                                onValueChange = { editNameInput = it },
                                label = { Text("Nama Kategori") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = editDescInput,
                                onValueChange = { editDescInput = it },
                                label = { Text("Deskripsi (Opsional)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (editNameInput.isNotBlank()) {
                                viewModel.updateCategory(selectedCategory!!.id, editNameInput, editDescInput) {
                                    showEditDialog = false
                                    selectedCategory = null
                                }
                            }
                        }) {
                            Text("Simpan")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditDialog = false }) {
                            Text("Batal")
                        }
                    }
                )
            }

            if (deleteId != null && isAdmin) {
                ConfirmDeleteDialog(
                    onConfirm = {
                        viewModel.deleteCategory(deleteId!!)
                        deleteId = null
                    },
                    onDismiss = { deleteId = null }
                )
            }
        }
    }
}
