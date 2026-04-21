package com.nutrisnap.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nutrisnap.data.ServiceLocator
import com.nutrisnap.ui.capture.CaptureScreen
import com.nutrisnap.ui.diary.DiaryScreen
import com.nutrisnap.ui.login.LoginScreen
import com.nutrisnap.ui.profile.ProfileScreen
import com.nutrisnap.ui.register.RegisterScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DIARY = "diary"
    const val CAPTURE = "capture"
    const val PROFILE = "profile"
}

@Composable
fun NutriSnapRoot() {
    val tokenState = ServiceLocator.tokenStore.token.collectAsState(initial = null)
    val navController = rememberNavController()
    val token = tokenState.value

    if (token == null) {
        // Initial boot — unknown state: show loader briefly
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val start = if (token.isBlank()) Routes.LOGIN else Routes.DIARY

    NavHost(navController = navController, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onAuthenticated = {
                    navController.navigate(Routes.DIARY) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onGoRegister = { navController.navigate(Routes.REGISTER) },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onAuthenticated = {
                    navController.navigate(Routes.DIARY) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onGoLogin = { navController.popBackStack() },
            )
        }
        composable(Routes.DIARY) {
            DiaryScreen(
                onAddMeal = { navController.navigate(Routes.CAPTURE) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.CAPTURE) {
            CaptureScreen(
                onSaved = { navController.popBackStack() },
                onCancel = { navController.popBackStack() },
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onAccountDeleted = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
    }
}
