package br.com.gucalabs.arqhub.features.login.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import br.com.gucalabs.arqhub.features.login.constants.LoginGraph
import br.com.gucalabs.arqhub.features.login.constants.LoginRoute
import br.com.gucalabs.arqhub.features.login.presentation.screen.LoginScreen

fun NavGraphBuilder.loginGraph(navController: NavController) {
    navigation<LoginGraph>(startDestination = LoginRoute) {
        composable<LoginRoute> {
            LoginScreen(
                navController = navController
            )
        }
    }
}
