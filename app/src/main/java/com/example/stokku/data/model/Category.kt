package com.example.stokku.data.model

import com.google.gson.annotations.SerializedName

data class Category(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("description") val description: String? = null
)

data class CategoryRequest(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?
)
