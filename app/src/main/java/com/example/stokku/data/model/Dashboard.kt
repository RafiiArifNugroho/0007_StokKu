package com.example.stokku.data.model

import com.google.gson.annotations.SerializedName

data class DashboardSummary(
    @SerializedName("total_items") val totalItems: Int,
    @SerializedName("total_categories") val totalCategories: Int,
    @SerializedName("total_suppliers") val totalSuppliers: Int,
    @SerializedName("stock_out_of_stock") val stockOutOfStock: Int,
    @SerializedName("stock_low") val stockLow: Int,
    @SerializedName("stock_safe") val stockSafe: Int
)

data class DashboardData(
    @SerializedName("summary") val summary: DashboardSummary,
    @SerializedName("low_stock_items") val lowStockItems: List<Item>?,
    @SerializedName("recent_stock_ins") val recentStockIns: List<StockIn>?,
    @SerializedName("recent_stock_outs") val recentStockOuts: List<StockOut>?
)
