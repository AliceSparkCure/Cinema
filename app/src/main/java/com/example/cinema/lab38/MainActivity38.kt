package com.example.cinema.lab38

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cinema.lab38.core.SessionManager.loggedEmail
import com.example.cinema.lab38.screens.AddEdit38
import com.example.cinema.lab38.screens.AddEditMode38
import com.example.cinema.lab38.screens.Auth38
import com.example.cinema.lab38.screens.Detail38
import com.example.cinema.lab38.screens.Main38
import com.example.cinema.lab38.screens.Settings38
import com.example.cinema.lab38.screens.Splash38
import com.example.cinema.lab38.ui.theme.CinemaTheme

class MainActivity38 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CinemaTheme {
                Nav38(onExit = { finish() })
            }
        }
    }
}

object Routes38 {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val MAIN = "main"
    const val DETAIL = "detail/{id}"
    const val ADD_EDIT = "add_edit/{mode}/{id}"
    const val SETTINGS = "settings"

    fun detail(id: Long) = "detail/$id"
    fun add() = "add_edit/add/-1"
    fun edit(id: Long) = "add_edit/edit/$id"
}

@Composable
private fun Nav38(onExit: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current

    NavHost(navController = nav, startDestination = Routes38.SPLASH) {

        composable(Routes38.SPLASH) {
            Splash38(onDone = {
                val target = if (context.loggedEmail != null) Routes38.MAIN else Routes38.AUTH
                nav.navigate(target) {
                    popUpTo(Routes38.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes38.AUTH) {
            Auth38(
                onAuthSuccess = {
                    nav.navigate(Routes38.MAIN) {
                        popUpTo(Routes38.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes38.MAIN) {
            Main38(
                onCardClick = { nav.navigate(Routes38.detail(it.id)) },
                onAddClick = { nav.navigate(Routes38.add()) },
                onSettingsClick = { nav.navigate(Routes38.SETTINGS) }
            )
        }

        composable(
            route = Routes38.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            val session = StaticData38.sessions.firstOrNull { it.id == id }
            if (session != null) {
                Detail38(
                    session = session,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate(Routes38.edit(session.id)) }
                )
            }
        }

        composable(
            route = Routes38.ADD_EDIT,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "add"
            val id = entry.arguments?.getLong("id") ?: -1L
            val initial = if (mode == "edit") StaticData38.sessions.firstOrNull { it.id == id } else null
            AddEdit38(
                mode = if (mode == "edit") AddEditMode38.EDIT else AddEditMode38.ADD,
                initial = initial,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes38.SETTINGS) {
            Settings38(
                onBack = { nav.popBackStack() },
                onChangeLab = onExit
            )
        }
    }
}