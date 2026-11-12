package com.example.stokku.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.stokku.StokKuApp
import com.example.stokku.ui.screen.*
import com.example.stokku.viewmodel.ViewModelFactory

@Composable
fun StokKuNavGraph(app: StokKuApp) {
    val navController = rememberNavController()
    val factory = ViewModelFactory(app.container)

    val navBackStackEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Beranda.route,
        Screen.Barang.route,
        Screen.Transaksi.route,
        Screen.Laporan.route,
        Screen.Profil.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController = navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateBeranda = {
                        navController.navigate(Screen.Beranda.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = viewModel(factory = factory),
                    onLoginSuccess = {
                        navController.navigate(Screen.Beranda.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = viewModel(factory = factory),
                    onRegisterSuccess = {
                        navController.popBackStack()
                    },
                    onNavigateLogin = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Beranda.route) {
                BerandaScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateCategories = { navController.navigate(Screen.Kategori.route) },
                    onNavigateSuppliers = { navController.navigate(Screen.Supplier.route) }
                )
            }
            composable(Screen.Barang.route) {
                BarangScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateAddItem = { navController.navigate(Screen.Kategori.route) },
                    onNavigateEditItem = { _ -> }
                )
            }
            composable(Screen.Kategori.route) {
                KategoriScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateUp = { navController.popBackStack() }
                )
            }
            composable(Screen.Supplier.route) {
                SupplierScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateUp = { navController.popBackStack() }
                )
            }
            composable(Screen.Transaksi.route) {
                TransaksiScreen(
                    onNavigateStockIn = { navController.navigate(Screen.StokMasuk.route) },
                    onNavigateStockOut = { navController.navigate(Screen.StokKeluar.route) }
                )
            }
            composable(Screen.StokMasuk.route) {
                StokMasukScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateUp = { navController.popBackStack() }
                )
            }
            composable(Screen.StokKeluar.route) {
                StokKeluarScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateUp = { navController.popBackStack() }
                )
            }
            composable(Screen.Laporan.route) {
                LaporanScreen(
                    viewModel = viewModel(factory = factory)
                )
            }
            composable(Screen.Profil.route) {
                ProfilScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateUserManagement = { navController.navigate(Screen.UserManagement.route) },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.UserManagement.route) {
                UserManagementScreen(
                    viewModel = viewModel(factory = factory),
                    onNavigateUp = { navController.popBackStack() }
                )
            }
        }
    }
}
