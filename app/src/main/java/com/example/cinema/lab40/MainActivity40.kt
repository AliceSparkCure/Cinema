package com.example.cinema.lab40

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
import com.example.cinema.lab40.core.SessionManager.loggedEmail
import com.example.cinema.lab40.screens.AddEdit40
import com.example.cinema.lab40.screens.Auth40
import com.example.cinema.lab40.screens.Detail40
import com.example.cinema.lab40.screens.MainScaffold40
import com.example.cinema.lab40.screens.Splash40
import com.example.cinema.lab40.ui.theme.CinemaTheme

class MainActivity40 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CinemaTheme { Nav40(onExit = { finish() }) }
        }
    }
}

object Routes40 {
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
private fun Nav40(onExit: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current

    NavHost(navController = nav, startDestination = Routes40.SPLASH) {

        composable(Routes40.SPLASH) {
            Splash40(onDone = {
                val target = if (context.loggedEmail != null) Routes40.MAIN_SCAFFOLD else Routes40.AUTH
                nav.navigate(target) { popUpTo(Routes40.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes40.AUTH) {
            Auth40(onAuthSuccess = {
                nav.navigate(Routes40.MAIN_SCAFFOLD) { popUpTo(Routes40.AUTH) { inclusive = true } }
            })
        }
        composable(Routes40.MAIN_SCAFFOLD) {
            MainScaffold40(
                onCardClick = { nav.navigate(Routes40.detail(it)) },
                onAddClick = { nav.navigate(Routes40.add()) },
                onExit = onExit
            )
        }
        composable(Routes40.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            Detail40(
                sessionId = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes40.edit(it)) }
            )
        }
        composable(Routes40.ADD_EDIT,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "add"
            val id = entry.arguments?.getLong("id") ?: -1L
            AddEdit40(
                sessionId = if (mode == "edit") id else null,
                onDone = { nav.popBackStack() }
            )
        }
    }
}