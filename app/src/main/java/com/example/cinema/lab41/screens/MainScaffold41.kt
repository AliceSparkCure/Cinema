package com.example.cinema.lab41.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

object Tabs41 {
    const val HOME = "tab_home"
    const val FAVORITES = "tab_favorites"
    const val SETTINGS = "tab_settings"
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Tabs41.HOME, "Главная", Icons.Default.Home),
    TabItem(Tabs41.FAVORITES, "Избранное", Icons.Default.Favorite),
    TabItem(Tabs41.SETTINGS, "Настройки", Icons.Default.Settings),
)

@Composable
fun MainScaffold41(
    onCardClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    onExit: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val nestedNav = rememberNavController()
    val backStackEntry by nestedNav.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.primary) {
                tabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            nestedNav.navigate(tab.route) {
                                popUpTo(nestedNav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                            unselectedIconColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(nestedNav, startDestination = Tabs41.HOME,
            modifier = Modifier.fillMaxSize().padding(padding)) {
            composable(Tabs41.HOME) {
                Main41(onCardClick = onCardClick, onAddClick = onAddClick)
            }
            composable(Tabs41.FAVORITES) {
                FavoritesScreen41(onCardClick = onCardClick)
            }
            composable(Tabs41.SETTINGS) {
                SettingsScreen41(onChangeLab = onExit, onOpenProfile = onOpenProfile)
            }
        }
    }
}