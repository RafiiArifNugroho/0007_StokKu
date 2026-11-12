package com.example.stokku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stokku.data.model.ReportResponse
import com.example.stokku.data.repository.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class ReportViewModel(private val reportRepository: ReportRepository) : ViewModel() {
    private val _reportResponse = MutableStateFlow<ReportResponse?>(null)
    val reportResponse: StateFlow<ReportResponse?> = _reportResponse.asStateFlow()

    private val _exportedFiles = MutableStateFlow<List<File>>(emptyList())
    val exportedFiles: StateFlow<List<File>> = _exportedFiles.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        loadExportedFiles()
    }

    fun loadReport(type: String, startDate: String? = null, endDate: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            val result = reportRepository.getReport(type, startDate, endDate)
            if (result.isSuccess) {
                _reportResponse.value = result.getOrNull()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal memuat laporan"
            }
            _isLoading.value = false
        }
    }

    fun exportCurrentReport() {
        val current = _reportResponse.value
        if (current == null) {
            _errorMessage.value = "Tidak ada laporan untuk diekspor"
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val result = reportRepository.exportReportToCsv(current)
            if (result.isSuccess) {
                _successMessage.value = "Laporan berhasil diekspor ke CSV"
                loadExportedFiles()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Gagal ekspor laporan"
            }
            _isLoading.value = false
        }
    }

    fun loadExportedFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            _exportedFiles.value = reportRepository.getExportedReports()
        }
    }
}
