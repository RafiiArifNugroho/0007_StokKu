package com.example.stokku.data.model

import com.google.gson.annotations.SerializedName

data class Meta(
    @SerializedName("page") val page: Int?,
    @SerializedName("limit") val limit: Int?,
    @SerializedName("total") val total: Int?
)

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T?,
    @SerializedName("meta") val meta: Meta?
)
