package com.example.stokku.data.model

import com.google.gson.annotations.SerializedName

data class Supplier(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("phone") val phone: String? = "",
    @SerializedName("email") val email: String? = null,
    @SerializedName("address") val address: String? = null
)

data class SupplierRequest(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String?,
    @SerializedName("address") val address: String?
)
