package com.example.cinema.lab39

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
import com.example.cinema.lab39.core.SessionManager.loggedEmail
import com.example.cinema.lab39.screens.AddEdit39
import com.example.cinema.lab39.screens.AddEditMode39
import com.example.cinema.lab39.screens.Auth39
import com.example.cinema.lab39.screens.Detail39
import com.example.cinema.lab39.screens.MainScaffold39
import com.example.cinema.lab39.screens.Splash39
import com.example.cinema.lab39.ui.theme.CinemaTheme

class MainActivity39 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CinemaTheme { Nav39(onExit = { finish() }) }
        }
    }
}

object Routes39 {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val MAIN_SCAFFOLD = "main_scaffold"
    const val DETAIL = "detail/{id}"
    const val ADD_EDIT = "add_edit/{mode}/{id}"

    fun detail(id: Long) = "detail/$id"
    fun add() = "add_edit/add/-1"
    fun edit(id: Long) = "add_edit/edit/$id"
}

@Composable
private fun Nav39(onExit: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current

    NavHost(navController = nav, startDestination = Routes39.SPLASH) {

        composable(Routes39.SPLASH) {
            Splash39(onDone = {
                val target = if (context.loggedEmail != null) Routes39.MAIN_SCAFFOLD else Routes39.AUTH
                nav.navigate(target) { popUpTo(Routes39.SPLASH) { inclusive = true } }
            })
        }

        composable(Routes39.AUTH) {
            Auth39(onAuthSuccess = {
                nav.navigate(Routes39.MAIN_SCAFFOLD) { popUpTo(Routes39.AUTH) { inclusive = true } }
            })
        }

        composable(Routes39.MAIN_SCAFFOLD) {
            MainScaffold39(
                onCardClick = { nav.navigate(Routes39.detail(it.id)) },
                onAddClick = { nav.navigate(Routes39.add()) },
                onExit = onExit
            )
        }

        composable(
            route = Routes39.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            StaticData39.sessions.firstOrNull { it.id == id }?.let { session ->
                Detail39(
                    session = session,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate(Routes39.edit(session.id)) }
                )
            }
        }

        composable(
            route = Routes39.ADD_EDIT,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "add"
            val id = entry.arguments?.getLong("id") ?: -1L
            val initial = if (mode == "edit") StaticData39.sessions.firstOrNull { it.id == id } else null
            AddEdit39(
                mode = if (mode == "edit") AddEditMode39.EDIT else AddEditMode39.ADD,
                initial = initial,
                onBack = { nav.popBackStack() }
            )
        }
    }
}