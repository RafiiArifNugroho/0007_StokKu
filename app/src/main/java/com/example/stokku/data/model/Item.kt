package com.example.stokku.data.model

import com.google.gson.annotations.SerializedName

data class Item(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("sku") val sku: String? = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("category_id") val categoryId: Int? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("supplier_id") val supplierId: Int? = null,
    @SerializedName("supplier_name") val supplierName: String? = null,
    @SerializedName("unit") val unit: String? = "",
    @SerializedName("price") val price: Double? = 0.0,
    @SerializedName("stock") val stock: Double? = 0.0,
    @SerializedName("min_stock") val minStock: Double? = 0.0,
    @SerializedName("stock_status") val stockStatus: String? = null
)

data class ItemRequest(
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("supplier_id") val supplierId: Int?,
    @SerializedName("sku") val sku: String,
    @SerializedName("name") val name: String,
    @SerializedName("unit") val unit: String,
    @SerializedName("price") val price: Double,
    @SerializedName("min_stock") val minStock: Double
)
