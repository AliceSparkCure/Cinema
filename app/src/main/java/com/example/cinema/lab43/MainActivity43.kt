package com.example.cinema.lab43

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cinema.lab43.core.SessionManager.loggedUserId
import com.example.cinema.lab43.screens.*
import com.example.cinema.lab43.ui.theme.CinemaTheme

class MainActivity43 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CinemaTheme { Nav43(onExit = { finish() }) }
        }
    }
}

object Routes43 {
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

private const val ANIM_MS = 280

@Composable
private fun Nav43(onExit: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = nav,
        startDestination = Routes43.SPLASH,
        enterTransition = {
            slideInHorizontally(animationSpec = tween(ANIM_MS)) { it } + fadeIn(tween(ANIM_MS))
        },
        exitTransition = {
            slideOutHorizontally(animationSpec = tween(ANIM_MS)) { -it / 3 } + fadeOut(tween(ANIM_MS))
        },
        popEnterTransition = {
            slideInHorizontally(animationSpec = tween(ANIM_MS)) { -it / 3 } + fadeIn(tween(ANIM_MS))
        },
        popExitTransition = {
            slideOutHorizontally(animationSpec = tween(ANIM_MS)) { it } + fadeOut(tween(ANIM_MS))
        }
    ) {
        composable(Routes43.SPLASH) {
            Splash43(onDone = {
                val target = if (context.loggedUserId != null) Routes43.MAIN_SCAFFOLD else Routes43.AUTH
                nav.navigate(target) { popUpTo(Routes43.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes43.AUTH) {
            Auth43(onAuthSuccess = {
                nav.navigate(Routes43.MAIN_SCAFFOLD) { popUpTo(Routes43.AUTH) { inclusive = true } }
            })
        }
        composable(Routes43.MAIN_SCAFFOLD) {
            MainScaffold43(
                onCardClick = { nav.navigate(Routes43.detail(it)) },
                onAddClick = { nav.navigate(Routes43.add()) },
                onExit = onExit,
                onOpenProfile = { nav.navigate(Routes43.PROFILE) }
            )
        }
        composable(
            route = Routes43.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            Detail43(
                sessionId = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes43.edit(it)) }
            )
        }
        composable(
            route = Routes43.ADD_EDIT,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "add"
            val id = entry.arguments?.getLong("id") ?: -1L
            AddEdit43(
                sessionId = if (mode == "edit") id else null,
                onDone = { nav.popBackStack() }
            )
        }
        composable(Routes43.PROFILE) {
            Profile43(onBack = { nav.popBackStack() })
        }
    }
}