package br.com.gucalabs.arqhub.features.splash.navigation
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import br.com.gucalabs.arqhub.features.splash.constants.SplashGraph
import br.com.gucalabs.arqhub.features.splash.constants.SplashRoute
import br.com.gucalabs.arqhub.features.splash.presentation.screen.SplashScreen

fun NavGraphBuilder.splashGraph(navController: NavController) {
    navigation<SplashGraph>(startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashScreen(navController = navController)
        }
    }
}
