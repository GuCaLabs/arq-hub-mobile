package br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.components.AppFeedbackErrorState
import br.com.gucalabs.arqhub.core.presentation.components.CardButton
import br.com.gucalabs.arqhub.core.presentation.components.InformationContainer
import br.com.gucalabs.arqhub.core.presentation.components.InformationItem
import br.com.gucalabs.arqhub.core.presentation.components.OptionItem
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.core.presentation.state.TopBarConfig
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.icons
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.preview.UserDetailPreviewParameterProvider
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserDetailIntent
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserDetailState
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserDetailViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UserDetailScreen(
    userId: String,
    onBack: () -> Unit,
    topBarStateManager: TopBarStateManager = koinInject(),
    viewModel: UserDetailViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(userId) {
        viewModel.onIntent(UserDetailIntent.LoadUser(userId))
    }

    LaunchedEffect(Unit) {
        topBarStateManager.updateConfig(
            TopBarConfig(
                isVisible = true,
                navigationIcon = icons.chevronLeft,
                onNavigationClick = onBack,
                actionIcon = icons.dotsVertical,
                onActionClick = { /* Show options menu */ }
            )
        )
    }

    UserDetailContent(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
private fun UserDetailContent(
    state: UserDetailState,
    onIntent: (UserDetailIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (state.userStatus == RequestStatus.ERROR) {
            AppFeedbackErrorState(
                headerText = "Detalhes",
                title = state.userError ?: "Erro ao carregar usuário",
                actionText = "Tentar novamente",
                onActionClick = { 
                    state.user?.id?.let { onIntent(UserDetailIntent.LoadUser(it)) }
                }
            )
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(all = spacing.s4),
            verticalArrangement = Arrangement.spacedBy(spacing.s4)
        ) {
            item {
                Text(
                    text = "Detalhes do usuário",
                    style = typography.titleSemiBold,
                    color = colors.onBackground
                )
            }

            if (state.userStatus == RequestStatus.LOADING) {
                item {
                    OptionItem(title = "", subtitle = "", isLoading = true)
                }
            } else if (state.user != null) {
                item {
                    OptionItem(
                        title = state.user.name,
                        subtitle = state.user.role.displayName,
                        statusLabel = if (state.user.isActive) "Ativo" else "Inativo",
                        isActive = state.user.isActive,
                        modifier = Modifier.background(colors.disabledContainer, RoundedCornerShape(8.dp))
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.s3)) {
                        Text(
                            text = "Informações",
                            style = typography.bodySemiBold,
                            color = colors.onBackground
                        )
                        InformationContainer {
                            InformationItem(
                                label = "E-mail",
                                value = state.user.email,
                                icon = icons.mail
                            )
                            InformationItem(
                                label = "Telefone",
                                value = "(00) 00000-0000", // Phone mapping if available in User model
                                icon = icons.call
                            )
                            InformationItem(
                                label = "Perfil",
                                value = state.user.role.displayName,
                                icon = icons.lock
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.s3)) {
                        Text(
                            text = "Áreas com acesso liberado",
                            style = typography.bodySemiBold,
                            color = colors.onBackground
                        )
                        
                        if (state.farmsStatus == RequestStatus.LOADING) {
                            CardButton(
                                title = "Carregando áreas...",
                                subtitle = "",
                                icon = icons.plantOutline,
                                onClick = {}
                            )
                        } else if (state.userFarms.isEmpty()) {
                            Text(
                                text = "Nenhuma área vinculada.",
                                style = typography.small,
                                color = colors.textMuted
                            )
                        } else {
                            state.userFarms.forEach { farm ->
                                CardButton(
                                    modifier = Modifier.fillMaxWidth(),
                                    title = farm.name,
                                    subtitle = "Fazenda",
                                    icon = icons.plantOutline,
                                    onClick = {}
                                )
                                Spacer(modifier = Modifier.height(spacing.s2))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun UserDetailScreenPreview(
    @PreviewParameter(UserDetailPreviewParameterProvider::class) state: UserDetailState
) {
    AppPreview {
        UserDetailContent(
            state = state,
            onIntent = {}
        )
    }
}
