package com.example.cinema.lab44.screens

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

object Tabs44 {
    const val HOME = "tab_home"
    const val FAVORITES = "tab_favorites"
    const val SETTINGS = "tab_settings"
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Tabs44.HOME, "Главная", Icons.Default.Home),
    TabItem(Tabs44.FAVORITES, "Избранное", Icons.Default.Favorite),
    TabItem(Tabs44.SETTINGS, "Настройки", Icons.Default.Settings),
)

@Composable
fun MainScaffold44(
    onCardClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    onExit: () -> Unit,
    onOpenProfile: () -> Unit,
    onChangeTheme: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onClearDb: () -> Unit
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
        NavHost(nestedNav, startDestination = Tabs44.HOME,
            modifier = Modifier.fillMaxSize().padding(padding)) {
            composable(Tabs44.HOME) {
                Main44(onCardClick = onCardClick, onAddClick = onAddClick)
            }
            composable(Tabs44.FAVORITES) {
                FavoritesScreen44(onCardClick = onCardClick)
            }
            composable(Tabs44.SETTINGS) {
                SettingsScreen44(
                    onChangeLab = onExit,
                    onOpenProfile = onOpenProfile,
                    onChangeTheme = onChangeTheme,
                    onLogout = onLogout,
                    onClearDb = onClearDb
                )
            }
        }
    }
}