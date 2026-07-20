package br.com.gucalabs.arqhub.features.home.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import br.com.gucalabs.arqhub.features.home.constants.FarmSelectionRoute
import br.com.gucalabs.arqhub.features.home.constants.HomeGraph
import br.com.gucalabs.arqhub.features.home.constants.HomeRoute
import br.com.gucalabs.arqhub.features.home.constants.ProfileRoute
import br.com.gucalabs.arqhub.features.home.presentation.screen.FarmSelectionScreen
import br.com.gucalabs.arqhub.features.home.presentation.screen.HomeScreen
import br.com.gucalabs.arqhub.features.profile.presentation.screen.ProfileScreen

fun NavGraphBuilder.homeGraph(navController: NavController) {
    navigation<HomeGraph>(startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                navController = navController
            )
        }
        composable<FarmSelectionRoute> {
            FarmSelectionScreen(
                navController = navController
            )
        }
        composable<ProfileRoute> {
            ProfileScreen(
                navController = navController
            )
        }
    }
}
