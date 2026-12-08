package com.example.ucp2pam_0230.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0230.UcpApp
import com.example.ucp2pam_0230.ui.auth.LoginScreen
import com.example.ucp2pam_0230.ui.auth.RegisterScreen
import com.example.ucp2pam_0230.ui.components.LoadingBox
import com.example.ucp2pam_0230.ui.katalog.HewanDetailScreen
import com.example.ucp2pam_0230.ui.katalog.HewanFormScreen
import com.example.ucp2pam_0230.ui.katalog.KatalogScreen

private sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data object LoggedIn : SessionState
}

/** Satu NavHost untuk seluruh aplikasi. Status login menentukan layar yang tampil. */
@Composable
fun AppNavHost() {
    val app = LocalContext.current.applicationContext as UcpApp
    val state by produceState<SessionState>(initialValue = SessionState.Loading) {
        app.container.sessionStore.session.collect { session ->
            value = if (session == null) SessionState.LoggedOut else SessionState.LoggedIn
        }
    }
    when (val s = state) {
        SessionState.Loading -> LoadingBox()
        else -> NavContent(s)
    }
}

private fun NavController.clearAndGo(route: String) {
    navigate(route) { popUpTo(graph.id) { inclusive = true } }
}

@Composable
private fun NavContent(state: SessionState) {
    val nav = rememberNavController()
    // Tujuan awal ditentukan sekali: sesi yang tersimpan melewati layar Login
    val start = remember { if (state is SessionState.LoggedIn) AppRoute.KATALOG.pattern else AppRoute.LOGIN.pattern }

    // Login berhasil membuka Katalog; logout atau token ditolak server kembali ke Login
    LaunchedEffect(state) {
        val current = nav.currentDestination?.route ?: return@LaunchedEffect
        val onAuthScreen = current == AppRoute.LOGIN.pattern || current == AppRoute.REGISTER.pattern
        if (state is SessionState.LoggedOut && !onAuthScreen) nav.clearAndGo(AppRoute.LOGIN.pattern)
        if (state is SessionState.LoggedIn && onAuthScreen) nav.clearAndGo(AppRoute.KATALOG.pattern)
    }

    NavHost(navController = nav, startDestination = start) {
        composable(AppRoute.LOGIN.pattern) {
            LoginScreen(onNavigateRegister = { nav.navigate(AppRoute.REGISTER.pattern) })
        }
        composable(AppRoute.REGISTER.pattern) {
            RegisterScreen(
                onRegistered = { nav.popBackStack() },
                onNavigateLogin = { nav.popBackStack() },
            )
        }
        composable(AppRoute.KATALOG.pattern) {
            KatalogScreen(
                onOpenDetail = { id -> nav.navigate(detailRoute(id)) },
                onAdd = { nav.navigate(formRoute()) },
            )
        }
        composable(
            AppRoute.DETAIL.pattern,
            arguments = listOf(navArgument(ARG_ID) { type = NavType.IntType }),
        ) {
            HewanDetailScreen(
                onBack = { nav.popBackStack() },
                onEdit = { id -> nav.navigate(formRoute(id)) },
            )
        }
        composable(
            AppRoute.FORM.pattern,
            arguments = listOf(navArgument(ARG_ID) { type = NavType.IntType; defaultValue = NO_ID }),
        ) {
            HewanFormScreen(onBack = { nav.popBackStack() })
        }
    }
}
