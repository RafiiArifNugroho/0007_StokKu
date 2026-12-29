package com.example.stokku.data.local

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportFileManager(private val context: Context) {

    fun saveReportCsv(reportType: String, headers: List<String>, rows: List<List<Any>>): File {
        val reportsDir = File(context.filesDir, "reports")
        if (!reportsDir.exists()) {
            reportsDir.mkdirs()
        }

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "laporan_${reportType}_${timeStamp}.csv"
        val file = File(reportsDir, fileName)

        FileOutputStream(file).use { fos ->
            OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                writer.write(headers.joinToString(",") { escapeCsv(it) } + "\n")
                for (row in rows) {
                    val formattedRow = row.map { cell ->
                        when (cell) {
                            is Double -> String.format(Locale.US, "%.2f", cell)
                            is Float -> String.format(Locale.US, "%.2f", cell.toDouble())
                            else -> escapeCsv(cell.toString())
                        }
                    }
                    writer.write(formattedRow.joinToString(",") + "\n")
                }
            }
        }
        return file
    }

    fun getReportsList(): List<File> {
        val reportsDir = File(context.filesDir, "reports")
        if (!reportsDir.exists()) return emptyList()
        return reportsDir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun readReportCsv(file: File): List<List<String>> {
        if (!file.exists()) return emptyList()
        val lines = file.readLines(StandardCharsets.UTF_8)
        return lines.map { line -> parseCsvLine(line) }
    }

    private fun escapeCsv(value: String): String {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\""
        }
        return value
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    result.add(sb.toString())
                    sb.setLength(0)
                }
                else -> {
                    sb.append(c)
                }
            }
            i++
        }
        result.add(sb.toString())
        return result
    }
}
