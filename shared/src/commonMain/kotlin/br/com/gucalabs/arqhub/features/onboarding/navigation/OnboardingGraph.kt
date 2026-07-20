package br.com.gucalabs.arqhub.features.onboarding.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import br.com.gucalabs.arqhub.features.onboarding.constants.OnboardingGraph
import br.com.gucalabs.arqhub.features.onboarding.constants.OnboardingRoute
import br.com.gucalabs.arqhub.features.onboarding.presentation.screen.OnboardingScreen

fun NavGraphBuilder.onboardingGraph(navController: NavController) {
    navigation<OnboardingGraph>(startDestination = OnboardingRoute) {
        composable<OnboardingRoute> {
            OnboardingScreen(
                navController = navController
            )
        }
    }
}
