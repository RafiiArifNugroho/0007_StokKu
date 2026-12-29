package com.example.stokku.data.model

import com.google.gson.annotations.SerializedName

data class ReportItem(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("sku") val sku: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("item_name") val itemName: String? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("supplier_name") val supplierName: String? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("price") val price: Double? = 0.0,
    @SerializedName("stock") val stock: Double? = 0.0,
    @SerializedName("min_stock") val minStock: Double? = 0.0,
    @SerializedName("quantity") val quantity: Double? = 0.0,
    @SerializedName("date") val date: String? = null,
    @SerializedName("note") val note: String? = null,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("total_value") val totalValue: Double? = 0.0
) {
    val displayName: String
        get() = name ?: itemName ?: "Barang #${id}"
}

data class ReportResponse(
    @SerializedName("report_type") val reportType: String = "",
    @SerializedName("start_date") val startDate: String? = null,
    @SerializedName("end_date") val endDate: String? = null,
    @SerializedName("items") val items: List<ReportItem> = emptyList()
)
