package br.com.gucalabs.arqhub.features.home.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.navigation.NavController
import br.com.gucalabs.arqhub.core.presentation.components.AiIconContainer
import br.com.gucalabs.arqhub.core.presentation.components.AppButton
import br.com.gucalabs.arqhub.core.presentation.components.AppButtonStyle
import br.com.gucalabs.arqhub.core.presentation.components.CardButton
import br.com.gucalabs.arqhub.core.presentation.components.CardButtonType
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.icons
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.shapes
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography
import br.com.gucalabs.arqhub.features.admin.constants.AdminGraph
import br.com.gucalabs.arqhub.features.home.constants.FarmSelectionRoute
import br.com.gucalabs.arqhub.features.home.constants.ProfileRoute
import br.com.gucalabs.arqhub.features.home.presentation.preview.HomePreviewParameterProvider
import br.com.gucalabs.arqhub.features.home.presentation.preview.HomePreviewState
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.HomeEffect
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.HomeIntent
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.HomeState
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.HomeViewModel
import br.com.gucalabs.arqhub.features.login.constants.LoginGraph
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    navController: NavController,
    topBarStateManager: TopBarStateManager = koinInject()
) {
    val state by viewModel.state.collectAsState()
    val userName by viewModel.userName.collectAsState(initial = "")
    val userEmail by viewModel.userEmail.collectAsState(initial = "")

    LaunchedEffect(Unit) {
        topBarStateManager.setVisibility(visible = false)

        viewModel.effects.collectLatest { effect ->
            when (effect) {
                HomeEffect.NavigateToLogin -> {
                    navController.navigate(LoginGraph) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
                HomeEffect.NavigateToAdmin -> {
                    navController.navigate(AdminGraph)
                }
                HomeEffect.NavigateToFarmSelection -> {
                    navController.navigate(FarmSelectionRoute)
                }
                HomeEffect.NavigateToProfile -> {
                    navController.navigate(ProfileRoute)
                }
            }
        }
    }

    HomeContent(
        state = state,
        userName = userName ?: "",
        userEmail = userEmail ?: "",
        onIntent = viewModel::onIntent
    )
}

@Composable
private fun HomeContent(
    state: HomeState,
    userName: String,
    userEmail: String,
    onIntent: (HomeIntent) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = colors.primary,
                            shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                        )
                        .padding(all = spacing.s4),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            text = "Olá, $userName",
                            style = typography.bodyBold.copy(color = colors.onPrimary)
                        )
                        Box(
                            modifier = Modifier.size(size = 32.dp)
                                .background(color = colors.primary, shape = CircleShape)
                                .clickable {},
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(size = 24.dp),
                                imageVector = icons.notifications,
                                tint = colors.onPrimary,
                                contentDescription = "Notificações",
                            )
                        }
                        Spacer(modifier = Modifier.size(size = spacing.s2))
                        Box(
                            modifier = Modifier.size(size = 32.dp)
                                .background(color = colors.background, shape = CircleShape)
                                .clickable { onIntent(HomeIntent.OnProfileClicked) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(size = 24.dp),
                                imageVector = icons.personOutline,
                                tint = colors.primary,
                                contentDescription = "Perfil",
                            )
                        }
                    }
                    Spacer(modifier = Modifier.size(size = spacing.s4))
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "NOME DA CONTA (GRUPO XXXX)",
                        style = typography.bodyBold.copy(color = colors.onPrimary)
                    )
                    Spacer(modifier = Modifier.size(size = spacing.s3))
                    // todo caioba esse card só pode ser exibido para superadmins e admins
                    CardButton(
                        modifier = Modifier.fillMaxWidth(),
                        icon = icons.admin,
                        title = "Painel administrativo",
                        subtitle = "Gerencia usuários, áreas e tarifas do sistema.",
                        onClick = {
                            onIntent(HomeIntent.OnAdminClicked)
                        },
                    )
                    Spacer(modifier = Modifier.size(size = spacing.s2))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = colors.background, shape = shapes.r2)
                            .then(
                                if (state.farms.size > 1) {
                                    Modifier.clickable { onIntent(HomeIntent.OnFarmSelectorClicked) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(all = spacing.s4),
                        verticalAlignment = Alignment.CenterVertically

                    ) {
                        Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            Text(text = "Área", style = typography.smallBold)
                            Spacer(modifier = Modifier.size(size = spacing.s1))
                            Text(text = state.selectedFarm?.name ?: "", style = typography.small)
                        }
                        if (state.farms.size > 1) {
                            Icon(
                                modifier = Modifier.size(size = 20.dp),
                                imageVector = icons.chevronDown,
                                tint = colors.onBackground,
                                contentDescription = "Seletor de fazenda",
                            )
                        }
                    }
                }

            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(all = spacing.s4),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier.size(size = 20.dp),
                        imageVector = icons.schedule,
                        tint = colors.onDisabledContainer,
                        contentDescription = "Última atualização",
                    )
                    Spacer(modifier = Modifier.size(size = spacing.s1))
                    Text(
                        text = "Dados atualizados há X min",
                        style = typography.small.copy(color = colors.onDisabledContainer)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.s4)
                        .border(width = 1.dp, shape = shapes.r2, color = colors.light)
                        .padding(all = spacing.s4),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s3)
                ) {
                    AiIconContainer(icon = icons.ai)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Insight de IA",
                            style = typography.smallBold.copy(color = colors.secondary)
                        )
                        Spacer(modifier = Modifier.size(size = spacing.s1))
                        Text(
                            text = "Título do Insight",
                            style = typography.bodyBold
                        )
                        Spacer(modifier = Modifier.size(size = spacing.s1))
                        Text(text = "Mensagem de coprpo do insight de IA", style = typography.small)
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(all = spacing.s4)
                ) {
                    Text(text = "Ações rápidas", style = typography.bodySemiBold)
                    Spacer(modifier = Modifier.size(size = spacing.s3))
                    Row {
                        CardButton(
                            title = "Estações",
                            icon = icons.plantOutline,
                            onClick = {
                                // todo caioba navegar
                            },
                            type = CardButtonType.Vertical
                        )
                        CardButton(
                            title = "Controladores",
                            icon = icons.cpu,
                            onClick = {
                                // todo caioba navegar
                            },
                            type = CardButtonType.Vertical
                        )
                        CardButton(
                            title = "Consumo",
                            icon = icons.paid,
                            onClick = {
                                // todo caioba navegar
                            },
                            type = CardButtonType.Vertical
                        )

                    }
                }
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(all = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("HOME SCREEN", style = typography.title)

            Spacer(modifier = Modifier.height(16.dp))

            Text("Usuário: $userName", style = typography.bodyBold)
            Text("E-mail: $userEmail", style = typography.body)

            state.selectedFarm?.let { farm ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Fazenda Selecionada: ${farm.name}",
                    style = typography.bodyBold.copy(color = colors.primary)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            AppButton(
                text = "Sair",
                onClick = { onIntent(HomeIntent.OnLogoutClicked) },
                style = AppButtonStyle.Danger,
                leadingIcon = icons.delete
            )
        }
    }
}

@Preview
@Composable
fun HomeScreenPreview(
    @PreviewParameter(HomePreviewParameterProvider::class) previewState: HomePreviewState
) {
    AppPreview {
        HomeContent(
            state = previewState.state,
            userName = previewState.userName,
            userEmail = previewState.userEmail,
            onIntent = {}
        )
    }
}
