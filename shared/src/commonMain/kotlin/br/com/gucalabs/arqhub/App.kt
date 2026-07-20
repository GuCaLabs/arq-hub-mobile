package br.com.gucalabs.arqhub

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import br.com.gucalabs.arqhub.core.presentation.components.AppSnackBar
import br.com.gucalabs.arqhub.core.presentation.components.AppSnackBarVisuals
import br.com.gucalabs.arqhub.core.presentation.components.AppTopBar
import br.com.gucalabs.arqhub.core.presentation.manager.SnackBarManager
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.features.account_selection.navigation.accountSelectionGraph
import br.com.gucalabs.arqhub.features.admin.navigation.adminGraph
import br.com.gucalabs.arqhub.features.home.navigation.homeGraph
import br.com.gucalabs.arqhub.features.login.navigation.loginGraph
import br.com.gucalabs.arqhub.features.onboarding.navigation.onboardingGraph
import br.com.gucalabs.arqhub.features.splash.constants.SplashGraph
import br.com.gucalabs.arqhub.features.splash.navigation.splashGraph
import org.koin.compose.koinInject
import pro.cashkeeper.inspektor.openInspektor

@Composable
@Preview
fun App() {
    AppTheme {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val snackbarManager = koinInject<SnackBarManager>()
        val topBarStateManager = koinInject<TopBarStateManager>()
        val topBarConfig by topBarStateManager.config.collectAsState()

        LaunchedEffect(Unit) {
            snackbarManager.messages.collect { snackbarMessage ->
                snackbarHostState.showSnackbar(
                    AppSnackBarVisuals(
                        message = snackbarMessage.message,
                        title = snackbarMessage.title,
                        type = snackbarMessage.type
                    )
                )
            }
        }

        Box {
            Scaffold(
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                containerColor = AppTheme.colors.background,
                topBar = {
                    if (topBarConfig.isVisible) {
                        AppTopBar(
                            title = topBarConfig.title,
                            style = topBarConfig.style,
                            navigationIcon = topBarConfig.navigationIcon,
                            onNavigationClick = topBarConfig.onNavigationClick,
                            actionIcon = topBarConfig.actionIcon,
                            onActionClick = topBarConfig.onActionClick,
                            currentStep = topBarConfig.currentStep,
                            totalSteps = topBarConfig.totalSteps
                        )
                    }
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        val visuals = data.visuals as? AppSnackBarVisuals
                        if (visuals != null) {
                            Column(
                                modifier = Modifier.padding(all = AppTheme.spacing.s4)
                            ) {
                                AppSnackBar(
                                    message = visuals.message,
                                    title = visuals.title,
                                    type = visuals.type,
                                    closeSnackBar = { data.dismiss() }
                                )
                            }

                        }
                    }
                }
            ) { paddingValues ->
                Box(modifier = Modifier.padding(paddingValues = paddingValues)) {
                    NavHost(
                        navController = navController,
                        startDestination = SplashGraph,
                    ) {
                        splashGraph(navController)
                        loginGraph(navController)
                        onboardingGraph(navController)
                        accountSelectionGraph(navController)
                        homeGraph(navController)
                        adminGraph(navController)
                    }
                }
            }

            // MANTER APENAS EM DEBUG
            Box(
                modifier = Modifier
                    .padding(
                        end = 0.dp,
                        bottom = 120.dp
                    )
                    .size(48.dp, 32.dp)
                    .align(Alignment.CenterEnd)
                    .clip(
                        CircleShape.copy(
                            topStart = RoundedCornerShape(16.dp).topStart,
                            bottomStart = RoundedCornerShape(16.dp).bottomStart,
                            bottomEnd = RoundedCornerShape(0.dp).bottomEnd,
                            topEnd =   RoundedCornerShape(0.dp).bottomEnd
                        )
                    )
                    .background(AppTheme.colors.secondary.copy(alpha = 0.4f))
                    .clickable { openInspektor() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppTheme.icons.analytics,
                    contentDescription = "Open Inspektor",
                    modifier = Modifier.size(20.dp),
                    tint = AppTheme.colors.white
                )
            }
        }
    }
}
