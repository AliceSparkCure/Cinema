package com.example.cinema.lab41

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
import com.example.cinema.lab41.core.SessionManager.loggedUserId
import com.example.cinema.lab41.screens.AddEdit41
import com.example.cinema.lab41.screens.Auth41
import com.example.cinema.lab41.screens.Detail41
import com.example.cinema.lab41.screens.MainScaffold41
import com.example.cinema.lab41.screens.Profile41
import com.example.cinema.lab41.screens.Splash41
import com.example.cinema.lab41.ui.theme.CinemaTheme

class MainActivity41 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CinemaTheme { Nav41(onExit = { finish() }) }
        }
    }
}

object Routes41 {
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
private fun Nav41(onExit: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current

    NavHost(navController = nav, startDestination = Routes41.SPLASH) {

        composable(Routes41.SPLASH) {
            Splash41(onDone = {
                val target = if (context.loggedUserId != null) Routes41.MAIN_SCAFFOLD else Routes41.AUTH
                nav.navigate(target) { popUpTo(Routes41.SPLASH) { inclusive = true } }
            })
        }

        composable(Routes41.AUTH) {
            Auth41(onAuthSuccess = {
                nav.navigate(Routes41.MAIN_SCAFFOLD) { popUpTo(Routes41.AUTH) { inclusive = true } }
            })
        }

        composable(Routes41.MAIN_SCAFFOLD) {
            MainScaffold41(
                onCardClick = { nav.navigate(Routes41.detail(it)) },
                onAddClick = { nav.navigate(Routes41.add()) },
                onExit = onExit,
                onOpenProfile = { nav.navigate(Routes41.PROFILE) }
            )
        }

        composable(
            route = Routes41.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            Detail41(
                sessionId = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes41.edit(it)) }
            )
        }

        composable(
            route = Routes41.ADD_EDIT,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "add"
            val id = entry.arguments?.getLong("id") ?: -1L
            AddEdit41(
                sessionId = if (mode == "edit") id else null,
                onDone = { nav.popBackStack() }
            )
        }

        composable(Routes41.PROFILE) {
            Profile41(onBack = { nav.popBackStack() })
        }
    }
}