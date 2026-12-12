package com.example.cinema.lab37

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cinema.lab37.screens.AddEdit37
import com.example.cinema.lab37.screens.AddEditMode37
import com.example.cinema.lab37.screens.Detail37
import com.example.cinema.lab37.screens.Main37
import com.example.cinema.lab37.screens.Settings37
import com.example.cinema.lab37.screens.Splash37
import com.example.cinema.ui.theme.CinemaTheme

class MainActivity37 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CinemaTheme {
                Nav37(onExit = { finish() })
            }
        }
    }
}

object Routes37 {
    const val SPLASH = "splash"
    const val MAIN = "main"
    const val DETAIL = "detail/{id}"
    const val ADD_EDIT = "add_edit/{mode}/{id}"
    const val SETTINGS = "settings"

    fun detail(id: Long) = "detail/$id"
    fun add() = "add_edit/add/-1"
    fun edit(id: Long) = "add_edit/edit/$id"
}

@Composable
private fun Nav37(onExit: () -> Unit) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes37.SPLASH) {

        composable(Routes37.SPLASH) {
            Splash37(onDone = {
                nav.navigate(Routes37.MAIN) {
                    popUpTo(Routes37.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes37.MAIN) {
            Main37(
                onCardClick = { nav.navigate(Routes37.detail(it.id)) },
                onAddClick = { nav.navigate(Routes37.add()) },
                onSettingsClick = { nav.navigate(Routes37.SETTINGS) }
            )
        }

        composable(
            route = Routes37.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            val session = StaticData37.sessions.firstOrNull { it.id == id }
            if (session != null) {
                Detail37(
                    session = session,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate(Routes37.edit(session.id)) }
                )
            }
        }

        composable(
            route = Routes37.ADD_EDIT,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "add"
            val id = entry.arguments?.getLong("id") ?: -1L
            val initial = if (mode == "edit") StaticData37.sessions.firstOrNull { it.id == id } else null
            AddEdit37(
                mode = if (mode == "edit") AddEditMode37.EDIT else AddEditMode37.ADD,
                initial = initial,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes37.SETTINGS) {
            Settings37(
                onBack = { nav.popBackStack() },
                onChangeLab = onExit
            )
        }
    }
}