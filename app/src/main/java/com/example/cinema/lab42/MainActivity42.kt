package com.example.cinema.lab42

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
import com.example.cinema.lab42.core.SessionManager.loggedUserId
import com.example.cinema.lab42.screens.AddEdit42
import com.example.cinema.lab42.screens.Auth42
import com.example.cinema.lab42.screens.Detail42
import com.example.cinema.lab42.screens.MainScaffold42
import com.example.cinema.lab42.screens.Profile42
import com.example.cinema.lab42.screens.Splash42
import com.example.cinema.lab42.ui.theme.CinemaTheme

class MainActivity42 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CinemaTheme { Nav42(onExit = { finish() }) }
        }
    }
}

object Routes42 {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val MAIN_SCAFFOLD = "main_scaffold"
    const val DETAIL = "detail/{id}"
    const val ADD_EDIT = "add_edit/{mode}/{id}"
    const val PROFILE = "profile"

    fun detail(id: Long) = "detail/$id"
    fun add() = "add_edit/add/-1"
    fun edit(id: Long) = "add_edit/edit/$id"
}

@Composable
private fun Nav42(onExit: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current

    NavHost(navController = nav, startDestination = Routes42.SPLASH) {

        composable(Routes42.SPLASH) {
            Splash42(onDone = {
                val target = if (context.loggedUserId != null) Routes42.MAIN_SCAFFOLD else Routes42.AUTH
                nav.navigate(target) { popUpTo(Routes42.SPLASH) { inclusive = true } }
            })
        }

        composable(Routes42.AUTH) {
            Auth42(onAuthSuccess = {
                nav.navigate(Routes42.MAIN_SCAFFOLD) { popUpTo(Routes42.AUTH) { inclusive = true } }
            })
        }

        composable(Routes42.MAIN_SCAFFOLD) {
            MainScaffold42(
                onCardClick = { nav.navigate(Routes42.detail(it)) },
                onAddClick = { nav.navigate(Routes42.add()) },
                onExit = onExit,
                onOpenProfile = { nav.navigate(Routes42.PROFILE) }
            )
        }

        composable(
            route = Routes42.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            Detail42(
                sessionId = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes42.edit(it)) }
            )
        }

        composable(
            route = Routes42.ADD_EDIT,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "add"
            val id = entry.arguments?.getLong("id") ?: -1L
            AddEdit42(
                sessionId = if (mode == "edit") id else null,
                onDone = { nav.popBackStack() }
            )
        }

        composable(Routes42.PROFILE) {
            Profile42(onBack = { nav.popBackStack() })
        }
    }
}