package com.example.stokku.data.model

import com.google.gson.annotations.SerializedName

data class StockOut(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("item_id") val itemId: Int? = null,
    @SerializedName("item_name") val itemName: String? = null,
    @SerializedName("quantity") val quantity: Double? = 0.0,
    @SerializedName("purpose") val purpose: String? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("note") val note: String? = null,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("user_name") val userName: String? = null
)

data class StockOutRequest(
    @SerializedName("item_id") val itemId: Int,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("purpose") val purpose: String,
    @SerializedName("date") val date: String,
    @SerializedName("note") val note: String?
)
