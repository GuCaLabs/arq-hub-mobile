package br.com.gucalabs.arqhub.features.profile.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import br.com.gucalabs.arqhub.core.presentation.components.AppButton
import br.com.gucalabs.arqhub.core.presentation.components.AppButtonStyle
import br.com.gucalabs.arqhub.core.presentation.components.AppTopBar
import br.com.gucalabs.arqhub.core.presentation.components.AppTopBarStyle
import br.com.gucalabs.arqhub.core.presentation.components.OptionItem
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.icons
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography
import br.com.gucalabs.arqhub.core.presentation.utils.CustomArrangement
import br.com.gucalabs.arqhub.features.login.constants.LoginGraph
import br.com.gucalabs.arqhub.features.profile.presentation.preview.ProfilePreviewParameterProvider
import br.com.gucalabs.arqhub.features.profile.presentation.viewmodel.ProfileEffect
import br.com.gucalabs.arqhub.features.profile.presentation.viewmodel.ProfileIntent
import br.com.gucalabs.arqhub.features.profile.presentation.viewmodel.ProfileState
import br.com.gucalabs.arqhub.features.profile.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    navController: NavController,
    topBarStateManager: TopBarStateManager = koinInject()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        topBarStateManager.setVisibility(visible = false)

        viewModel.effects.collectLatest { effect ->
            when (effect) {
                ProfileEffect.NavigateToLogin -> {
                    navController.navigate(LoginGraph) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }

                ProfileEffect.NavigateBack -> {
                    navController.popBackStack()
                }
            }
        }
    }

    ProfileContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBackClick = { navController.popBackStack() }
    )
}

@Composable
private fun ProfileContent(
    state: ProfileState,
    onIntent: (ProfileIntent) -> Unit,
    onBackClick: () -> Unit
) {
    val user = state.user
    val initials = user?.name?.split(" ")
        ?.filter { it.isNotEmpty() }
        ?.take(2)
        ?.joinToString("") { it.take(1).uppercase() } ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Header with primary color
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = colors.primary,
                    shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                )
                .padding(bottom = spacing.s6),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppTopBar(
                style = AppTopBarStyle.Secondary,
                navigationIcon = icons.chevronLeft,
                onNavigationClick = onBackClick
            )

            Spacer(modifier = Modifier.height(spacing.s4))

            // Avatar Circle
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(colors.white),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = typography.title.copy(color = colors.primary),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(spacing.s4))

            Text(
                text = user?.name ?: "",
                style = typography.subheading.copy(color = colors.background),
                textAlign = TextAlign.Center
            )

            Text(
                text = user?.email ?: "",
                style = typography.body.copy(color = colors.background),
                textAlign = TextAlign.Center
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = spacing.s4),
            verticalArrangement = CustomArrangement.Vertical.BottomLastItem
        ) {
            item { Spacer(modifier = Modifier.height(spacing.s4)) }

            item {
                OptionItem(
                    title = "Dados do perfil",
                    onClick = { /* Navigate */ },
                    height = 40.dp
                )
                Spacer(modifier = Modifier.size(size = spacing.s2))
                OptionItem(
                    title = "Termos de Uso",
                    onClick = { /* Navigate */ },
                    height = 40.dp
                )
                Spacer(modifier = Modifier.size(size = spacing.s2))
                OptionItem(
                    title = "Política de Privacidade",
                    onClick = { /* Navigate */ },
                    height = 40.dp
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.s8, bottom = spacing.s4),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.s2)
                ) {
                    Text(
                        text = "v2.0.0-1",
                        style = typography.small,
                        color = colors.textMuted
                    )

                    AppButton(
                        text = "Excluir conta",
                        onClick = { onIntent(ProfileIntent.OnDeleteAccountClicked) },
                        style = AppButtonStyle.Danger,
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppButton(
                        text = "Sair",
                        onClick = { onIntent(ProfileIntent.OnLogoutClicked) },
                        style = AppButtonStyle.Primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun ProfileScreenPreview(
    @PreviewParameter(ProfilePreviewParameterProvider::class) state: ProfileState
) {
    AppPreview {
        ProfileContent(
            state = state,
            onIntent = {},
            onBackClick = {}
        )
    }
}
