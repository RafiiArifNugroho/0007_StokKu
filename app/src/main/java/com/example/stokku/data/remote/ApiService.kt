package com.example.stokku.data.remote

import com.example.stokku.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<ApiResponse<RefreshData>>

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest?): Response<ApiResponse<Unit>>

    @GET("dashboard")
    suspend fun getDashboard(): Response<ApiResponse<DashboardData>>

    // Categories
    @GET("categories")
    suspend fun getCategories(@Query("search") search: String? = null): Response<ApiResponse<List<Category>>>

    @POST("categories")
    suspend fun createCategory(@Body request: CategoryRequest): Response<ApiResponse<Any>>

    @PUT("categories/{id}")
    suspend fun updateCategory(@Path("id") id: Int, @Body request: CategoryRequest): Response<ApiResponse<Any>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Suppliers
    @GET("suppliers")
    suspend fun getSuppliers(@Query("search") search: String? = null): Response<ApiResponse<List<Supplier>>>

    @POST("suppliers")
    suspend fun createSupplier(@Body request: SupplierRequest): Response<ApiResponse<Any>>

    @PUT("suppliers/{id}")
    suspend fun updateSupplier(@Path("id") id: Int, @Body request: SupplierRequest): Response<ApiResponse<Any>>

    @DELETE("suppliers/{id}")
    suspend fun deleteSupplier(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Items
    @GET("items")
    suspend fun getItems(
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Int? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<Item>>>

    @GET("items/{id}")
    suspend fun getItemById(@Path("id") id: Int): Response<ApiResponse<Item>>

    @POST("items")
    suspend fun createItem(@Body request: ItemRequest): Response<ApiResponse<Any>>

    @PUT("items/{id}")
    suspend fun updateItem(@Path("id") id: Int, @Body request: ItemRequest): Response<ApiResponse<Any>>

    @DELETE("items/{id}")
    suspend fun deleteItem(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Stock Ins
    @GET("stock-ins")
    suspend fun getStockIns(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<List<StockIn>>>

    @POST("stock-ins")
    suspend fun createStockIn(@Body request: StockInRequest): Response<ApiResponse<Any>>

    @DELETE("stock-ins/{id}")
    suspend fun deleteStockIn(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Stock Outs
    @GET("stock-outs")
    suspend fun getStockOuts(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<List<StockOut>>>

    @POST("stock-outs")
    suspend fun createStockOut(@Body request: StockOutRequest): Response<ApiResponse<Any>>

    @DELETE("stock-outs/{id}")
    suspend fun deleteStockOut(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Users
    @GET("users")
    suspend fun getUsers(): Response<ApiResponse<List<User>>>

    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<ApiResponse<Any>>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body request: UpdateUserRequest): Response<ApiResponse<Any>>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Reports
    @GET("reports")
    suspend fun getReport(
        @Query("type") type: String,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<ReportResponse>>

    @GET("reports/{type}")
    suspend fun getReportByType(
        @Path("type") type: String,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<ReportResponse>>

    // Profile
    @GET("profile")
    suspend fun getProfile(): Response<ApiResponse<User>>

    @PUT("profile")
    suspend fun updateProfile(@Body request: UpdateUserRequest): Response<ApiResponse<User>>

    @PUT("profile/password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<Unit>>
}
