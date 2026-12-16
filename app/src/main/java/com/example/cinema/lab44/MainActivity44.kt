package com.example.cinema.lab44

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cinema.lab44.core.SessionManager
import com.example.cinema.lab44.core.SessionManager.loggedUserId
import com.example.cinema.lab44.screens.*
import com.example.cinema.lab44.ui.theme.CinemaTheme
import com.example.cinema.lab44.core.SessionManager.isDarkTheme

class MainActivity44 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var dark by remember { mutableStateOf(context.isDarkTheme) }
            CinemaTheme(darkTheme = dark) {
                Nav44(
                    onExit = { finish() },
                    onChangeTheme = { newDark ->
                        dark = newDark                      // ← обновляем state — тема меняется сразу
                        context.isDarkTheme = newDark       // ← сохраняем в prefs
                    }
                )
            }
        }
    }
}

object Routes44 {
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
private fun Nav44(onExit: () -> Unit, onChangeTheme: (Boolean) -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = nav,
        startDestination = Routes44.SPLASH,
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
        composable(Routes44.SPLASH) {
            Splash44(onDone = {
                val target = if (context.loggedUserId != null) Routes44.MAIN_SCAFFOLD else Routes44.AUTH
                nav.navigate(target) { popUpTo(Routes44.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes44.AUTH) {
            Auth44(onAuthSuccess = {
                nav.navigate(Routes44.MAIN_SCAFFOLD) { popUpTo(Routes44.AUTH) { inclusive = true } }
            })
        }
        composable(Routes44.MAIN_SCAFFOLD) {
            MainScaffold44(
                onCardClick = { nav.navigate(Routes44.detail(it)) },
                onAddClick = { nav.navigate(Routes44.add()) },
                onExit = onExit,
                onOpenProfile = { nav.navigate(Routes44.PROFILE) },
                onChangeTheme = onChangeTheme,
                onLogout = {
                    SessionManager.clearSession(context)
                    nav.navigate(Routes44.AUTH) { popUpTo(0) { inclusive = true } }
                },
                onClearDb = {
                    SessionManager.clearSession(context)
                    nav.navigate(Routes44.AUTH) { popUpTo(0) { inclusive = true } }
                }
            )
        }
        composable(
            route = Routes44.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            Detail44(sessionId = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes44.edit(it)) })
        }
        composable(
            route = Routes44.ADD_EDIT,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val mode = entry.arguments?.getString("mode") ?: "add"
            val id = entry.arguments?.getLong("id") ?: -1L
            AddEdit44(sessionId = if (mode == "edit") id else null,
                onDone = { nav.popBackStack() })
        }
        composable(Routes44.PROFILE) {
            Profile44(onBack = { nav.popBackStack() })
        }
    }
}