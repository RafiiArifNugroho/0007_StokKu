package com.example.stokku.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")

    object Beranda : Screen("beranda")
    object Barang : Screen("barang")
    object ItemDetail : Screen("item_detail/{itemId}") {
        fun createRoute(itemId: Int) = "item_detail/$itemId"
    }
    object ItemForm : Screen("item_form?itemId={itemId}") {
        fun createRoute(itemId: Int? = null) = if (itemId != null) "item_form?itemId=$itemId" else "item_form"
    }
    object Kategori : Screen("kategori")
    object Supplier : Screen("supplier")
    object SupplierDetail : Screen("supplier_detail/{supplierId}") {
        fun createRoute(supplierId: Int) = "supplier_detail/$supplierId"
    }
    object Transaksi : Screen("transaksi")
    object StokMasuk : Screen("stok_masuk")
    object StokKeluar : Screen("stok_keluar")
    object Laporan : Screen("laporan")
    object Profil : Screen("profil")
    object UserManagement : Screen("user_management")
}
