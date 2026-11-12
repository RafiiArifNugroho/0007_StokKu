package com.example.stokku.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

sealed class NavigationItem(val route: String, val title: String, val icon: ImageVector) {
    object Beranda : NavigationItem(Screen.Beranda.route, "Beranda", Icons.Default.Home)
    object Barang : NavigationItem(Screen.Barang.route, "Barang", Icons.Default.Inventory)
    object Transaksi : NavigationItem(Screen.Transaksi.route, "Transaksi", Icons.Default.SwapHoriz)
    object Laporan : NavigationItem(Screen.Laporan.route, "Laporan", Icons.Default.Assessment)
    object Profil : NavigationItem(Screen.Profil.route, "Profil", Icons.Default.Person)
}

@Composable
fun BottomNavBar(navController: NavController) {
    val items = listOf(
        NavigationItem.Beranda,
        NavigationItem.Barang,
        NavigationItem.Transaksi,
        NavigationItem.Laporan,
        NavigationItem.Profil
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
