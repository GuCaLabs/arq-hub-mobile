package br.com.gucalabs.arqhub.features.splash.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.features.account_selection.constants.AccountSelectionGraph
import br.com.gucalabs.arqhub.features.home.constants.HomeGraph
import br.com.gucalabs.arqhub.features.login.constants.LoginGraph
import br.com.gucalabs.arqhub.features.onboarding.constants.OnboardingGraph
import br.com.gucalabs.arqhub.features.splash.presentation.preview.SplashPreviewParameterProvider
import br.com.gucalabs.arqhub.features.splash.presentation.viewmodel.SplashEffect
import br.com.gucalabs.arqhub.features.splash.presentation.viewmodel.SplashViewModel
import arqhub.shared.generated.resources.Res
import arqhub.shared.generated.resources.compose_multiplatform
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SplashScreen(
    viewModel: SplashViewModel = koinViewModel(),
    navController: NavController,
    topBarStateManager: TopBarStateManager = koinInject()
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        topBarStateManager.hide()
        isVisible = true
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                SplashEffect.NavigateToHome -> {
                    navController.navigate(HomeGraph) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }

                SplashEffect.NavigateToLogin -> {
                    navController.navigate(LoginGraph) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }

                SplashEffect.NavigateToAccountSelection -> {
                    navController.navigate(AccountSelectionGraph) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }

                SplashEffect.NavigateToOnboarding -> {
                    navController.navigate(OnboardingGraph) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }
    }

    SplashContent(isVisible = isVisible)
}

@Composable
private fun SplashContent(isVisible: Boolean) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(color = AppTheme.colors.primary)
                .padding(all = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(animationSpec = tween(durationMillis = 1000)) +
                    scaleIn(initialScale = 0.8f, animationSpec = tween(durationMillis = 1000))
        ) {
            Image(
                modifier = Modifier.size(size = 100.dp),
                painter = painterResource(resource = Res.drawable.compose_multiplatform),
                contentDescription = null,
            )
        }
    }
}

@Preview
@Composable
fun SplashScreenPreview(
    @PreviewParameter(SplashPreviewParameterProvider::class) isVisible: Boolean
) {
    AppPreview {
        SplashContent(isVisible = isVisible)
    }
}
