package br.com.gucalabs.arqhub.features.account_selection.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import br.com.gucalabs.arqhub.features.account_selection.constants.AccountSelectionGraph
import br.com.gucalabs.arqhub.features.account_selection.constants.AccountSelectionRoute
import br.com.gucalabs.arqhub.features.account_selection.presentation.screen.AccountSelectionScreen
import br.com.gucalabs.arqhub.features.home.constants.HomeGraph
import br.com.gucalabs.arqhub.features.login.constants.LoginGraph

fun NavGraphBuilder.accountSelectionGraph(navController: NavController) {
    navigation<AccountSelectionGraph>(startDestination = AccountSelectionRoute) {
        composable<AccountSelectionRoute> {
            AccountSelectionScreen(
                onNavigateToHome = {
                    navController.navigate(HomeGraph) {
                        popUpTo(AccountSelectionGraph) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(LoginGraph) {
                        popUpTo(AccountSelectionGraph) { inclusive = true }
                    }
                }
            )
        }
    }
}
