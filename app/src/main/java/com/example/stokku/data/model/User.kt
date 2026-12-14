package com.example.stokku.data.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("role") val role: String = "staf",
    @SerializedName("is_active") val isActive: Boolean? = true
)

data class CreateUserRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String
)

data class UpdateUserRequest(
    @SerializedName("name") val name: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("is_active") val isActive: Boolean?
)

data class ChangePasswordRequest(
    @SerializedName("old_password") val oldPassword: String?,
    @SerializedName("new_password") val newPassword: String
)
