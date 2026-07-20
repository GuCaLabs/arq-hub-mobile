package br.com.gucalabs.arqhub.features.onboarding.presentation.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import br.com.gucalabs.arqhub.core.presentation.components.AppButton
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography
import br.com.gucalabs.arqhub.features.account_selection.constants.AccountSelectionGraph
import br.com.gucalabs.arqhub.features.home.constants.HomeGraph
import br.com.gucalabs.arqhub.features.onboarding.constants.OnboardingPage
import br.com.gucalabs.arqhub.features.onboarding.presentation.preview.OnboardingPreviewParameterProvider
import br.com.gucalabs.arqhub.features.onboarding.presentation.viewmodel.OnboardingEffect
import br.com.gucalabs.arqhub.features.onboarding.presentation.viewmodel.OnboardingViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = koinViewModel(),
    navController: NavController,
    topBarStateManager: TopBarStateManager = koinInject()
) {
    LaunchedEffect(Unit) {
        topBarStateManager.setVisibility(visible = false)

        viewModel.effects.collectLatest { effect ->
            when (effect) {
                OnboardingEffect.NavigateToHome -> {
                    navController.navigate(HomeGraph) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
                OnboardingEffect.NavigateToAccountSelection -> {
                    navController.navigate(AccountSelectionGraph) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }
    }

    OnboardingContent(
        onComplete = viewModel::completeOnboarding
    )
}

@Composable
private fun OnboardingContent(
    initialPage: Int = 0,
    onComplete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val pages = OnboardingPage.entries
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pages.size }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { index ->
            OnboardingPageContent(page = pages[index])
        }

        // Bottom Content
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.8f)
                        )
                    )
                )
                .padding(spacing.s4),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Card Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = colors.background, shape = RoundedCornerShape(8.dp))
                    .border(width = 1.dp, color = colors.light, shape = RoundedCornerShape(8.dp))
                    .padding(spacing.s4),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) colors.primary else colors.light)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = pages[pagerState.currentPage].title,
                        style = typography.bodyBold,
                        color = colors.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = pages[pagerState.currentPage].description,
                        style = typography.small,
                        color = colors.onBackground,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Button
            val isLastPage = pagerState.currentPage == pages.size - 1
            AppButton(
                text = if (isLastPage) "Começar" else "Próximo",
                onClick = {
                    if (isLastPage) {
                        onComplete()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
         Image(
             painter = painterResource(page.imageRes),
             contentDescription = null,
             modifier = Modifier.fillMaxSize(),
             contentScale = ContentScale.Crop
         )
    }
}

@Preview
@Composable
fun OnboardingScreenPreview(
    @PreviewParameter(OnboardingPreviewParameterProvider::class) page: Int
) {
    AppPreview {
        OnboardingContent(
            initialPage = page,
            onComplete = {}
        )
    }
}
