package br.com.gucalabs.arqhub.features.login.presentation.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.components.AppButton
import br.com.gucalabs.arqhub.core.presentation.components.AppButtonStyle
import br.com.gucalabs.arqhub.core.presentation.components.AppTextField
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.shapes
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.utils.CustomArrangement
import br.com.gucalabs.arqhub.core.utils.AppInfo
import br.com.gucalabs.arqhub.features.account_selection.constants.AccountSelectionGraph
import br.com.gucalabs.arqhub.features.home.constants.HomeGraph
import br.com.gucalabs.arqhub.features.onboarding.constants.OnboardingGraph
import br.com.gucalabs.arqhub.features.login.presentation.preview.LoginPreviewParameterProvider
import br.com.gucalabs.arqhub.features.login.presentation.viewmodel.LoginEffect
import br.com.gucalabs.arqhub.features.login.presentation.viewmodel.LoginIntent
import br.com.gucalabs.arqhub.features.login.presentation.viewmodel.LoginState
import br.com.gucalabs.arqhub.features.login.presentation.viewmodel.LoginViewModel
import arqhub.shared.generated.resources.Res
import arqhub.shared.generated.resources.compose_multiplatform
import kotlinx.coroutines.flow.SharedFlow
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(
    navController: androidx.navigation.NavController,
    topBarStateManager: TopBarStateManager = koinInject()
) {
    val viewModel = koinViewModel<LoginViewModel>()
    val state by viewModel.state.collectAsState()
    val appInfo = koinInject<AppInfo>()

    LaunchedEffect(Unit) {
        topBarStateManager.hide()
    }

    LoginContent(
        state = state,
        onIntent = viewModel::onIntent,
        effects = viewModel.effects,
        onLoginSuccess = {
            navController.navigate(HomeGraph) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        },
        onNavigateToAccountSelection = {
            navController.navigate(AccountSelectionGraph) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        },
        onNavigateToOnboarding = {
            navController.navigate(OnboardingGraph) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        },
        appVersion = appInfo.version
    )
}

@Composable
fun LoginContent(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit,
    effects: SharedFlow<LoginEffect>,
    onLoginSuccess: () -> Unit,
    onNavigateToAccountSelection: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    appVersion: String = "1.0.0"
) {
    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToHome -> {
                    onLoginSuccess()
                }
                LoginEffect.NavigateToAccountSelection -> {
                    onNavigateToAccountSelection()
                }
                LoginEffect.NavigateToOnboarding -> {
                    onNavigateToOnboarding()
                }
            }
        }
    }


    Box {
        Column(modifier = Modifier.fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .background(
                        color = colors.primary,
                        shape = RoundedCornerShape(
                            bottomEnd = 8.dp,
                            bottomStart = 8.dp,
                        )
                    )
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .weight(1f)
            ) {}
            Column(
                modifier = Modifier.background(color = colors.background).fillMaxHeight()
                    .weight(1f)
                    .fillMaxWidth()
            ) { }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = CustomArrangement.Vertical.CenterFirstAndBottomSecondItem
        ) {
            item {
                Column(
                    modifier = Modifier.padding(all = spacing.s4),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        modifier = Modifier.size(size = 100.dp),
                        painter = painterResource(resource = Res.drawable.compose_multiplatform),
                        contentDescription = null,
                    )

                    Spacer(modifier = Modifier.height(spacing.s7))

                    Column(
                        modifier = Modifier.background(
                            color = colors.background,
                            shape = shapes.r2
                        )
                            .border(
                                width = 1.dp,
                                color = colors.light,
                                shape = shapes.r2
                            )
                            .padding(all = spacing.s4)
                    ) {
                        AppTextField(
                            value = state.email,
                            onValueChange = {
                                onIntent(LoginIntent.OnEmailChanged(it))
                            },
                            label = "E-mail",
                            placeholder = "Digite seu e-mail",
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = AppTheme.icons.mail,
                            singleLine = true,
                        )

                        Spacer(modifier = Modifier.height(spacing.s4))

                        AppTextField(
                            value = state.password,
                            onValueChange = {
                                onIntent(LoginIntent.OnPasswordChanged(it))
                            },
                            label = "Senha",
                            placeholder = "Digite sua senha",
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = AppTheme.icons.lock,
                            isPassword = true,
                            singleLine = true,
                        )

                        Spacer(modifier = Modifier.height(spacing.s8))

                        AppButton(
                            text = "Entrar",
                            onClick = {
                                onIntent(LoginIntent.OnLoginClicked)
                            },
                            enabled = state.isFormValid,
                            isLoading = state.status == RequestStatus.LOADING,
                        )

                        Spacer(modifier = Modifier.height(spacing.s4))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f))
                            Text(
                                text = " ou ",
                                style = AppTheme.typography.small,
                                modifier = Modifier.padding(horizontal = spacing.s2)
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(spacing.s4))

                        AppButton(
                            text = "Entrar com Google",
                            onClick = {
                                onIntent(LoginIntent.OnGoogleLoginClicked)
                            },
                            style = AppButtonStyle.Tonal,
                            isLoading = state.status == RequestStatus.LOADING,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

            }

            item {
                Column(
                    modifier =
                        Modifier
                            .padding(spacing.s6),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(text = "Esqueci minha senha", style = AppTheme.typography.body)
                    Spacer(modifier = Modifier.size(spacing.s4))
                    Text(text = "Preciso de ajuda", style = AppTheme.typography.body)
                    Spacer(modifier = Modifier.size(spacing.s7))
                    Text(text = "v$appVersion", style = AppTheme.typography.small)
                }
            }
        }

    }
}

@Preview
@Composable
fun LoginScreenPreview(
    @PreviewParameter(LoginPreviewParameterProvider::class) state: LoginState
) {
    AppPreview {
        LoginContent(
            state = state,
            onIntent = {},
            effects = kotlinx.coroutines.flow.MutableSharedFlow(),
            onLoginSuccess = {},
            onNavigateToAccountSelection = {},
            onNavigateToOnboarding = {}
        )
    }
}
