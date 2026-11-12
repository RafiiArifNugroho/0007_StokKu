package com.example.stokku.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@OptIn(FlowPreview::class)
@Composable
fun SearchField(
    query: String,
    onQueryChanged: (String) -> Unit,
    placeholder: String = "Cari...",
    modifier: Modifier = Modifier
) {
    var textState by remember(query) { mutableStateOf(query) }
    val keyboardController = LocalSoftwareKeyboardController.current

    val debouncedSearch = remember {
        MutableStateFlow(query)
    }

    LaunchedEffect(debouncedSearch) {
        debouncedSearch
            .debounce(300L)
            .distinctUntilChanged()
            .onEach { q ->
                if (q != query) {
                    onQueryChanged(q)
                }
            }
            .launchIn(this)
    }

    OutlinedTextField(
        value = textState,
        onValueChange = {
            textState = it
            debouncedSearch.value = it
        },
        placeholder = { Text(text = placeholder) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Ikon Cari"
            )
        },
        trailingIcon = {
            if (textState.isNotEmpty()) {
                IconButton(
                    onClick = {
                        textState = ""
                        debouncedSearch.value = ""
                        onQueryChanged("")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Hapus Pencarian"
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            keyboardController?.hide()
            onQueryChanged(textState)
        }),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
