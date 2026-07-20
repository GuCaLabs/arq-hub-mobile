package br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.presentation.components.AppChip
import br.com.gucalabs.arqhub.core.presentation.components.AppChipStyle
import br.com.gucalabs.arqhub.core.presentation.components.AppFeedbackErrorState
import br.com.gucalabs.arqhub.core.presentation.components.AppTextField
import br.com.gucalabs.arqhub.core.presentation.components.OptionItem
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.core.presentation.state.TopBarConfig
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.icons
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.preview.UserListPreviewParameterProvider
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFilter
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserIntent
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserState
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UserListScreen(
    onBack: () -> Unit,
    onNavigateToAddUser: () -> Unit,
    onNavigateToUserDetail: (String) -> Unit,
    topBarStateManager: TopBarStateManager = koinInject(),
    viewModel: UserViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        topBarStateManager.updateConfig(
            TopBarConfig(
                isVisible = true,
                navigationIcon = icons.chevronLeft,
                onNavigationClick = onBack,
                actionIcon = icons.add,
                onActionClick = onNavigateToAddUser
            )
        )
    }

    UserListContent(
        state = state,
        onIntent = { intent ->
            if (intent is UserIntent.OnUserClicked) {
                onNavigateToUserDetail(intent.user.id)
            } else if (intent is UserIntent.OnAddUserClicked) {
                onNavigateToAddUser()
            } else {
                viewModel.onIntent(intent)
            }
        }
    )
}

@Composable
private fun UserListContent(
    state: UserState,
    onIntent: (UserIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (state.status == RequestStatus.ERROR) {
            AppFeedbackErrorState(
                headerText = "Usuários",
                title = state.error ?: "Não foi possível carregar os usuários",
                actionText = "Tentar novamente",
                onActionClick = { onIntent(UserIntent.LoadUsers) }
            )
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(all = spacing.s4),
            verticalArrangement = Arrangement.spacedBy(spacing.s4)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.s2)) {
                    Text(
                        text = "Usuários",
                        style = typography.titleSemiBold,
                        color = colors.onBackground
                    )
                    Text(
                        text = "Gerencie acessos, permissões e áreas vinculadas aos usuários.",
                        style = typography.body,
                        color = colors.textMuted
                    )
                }
            }

            item {
                AppTextField(
                    value = state.searchQuery,
                    onValueChange = { onIntent(UserIntent.OnSearchQueryChanged(it)) },
                    placeholder = "Buscar por nome ou e-mail",
                    leadingIcon = icons.search,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                FilterSection(
                    selectedFilter = state.selectedFilter,
                    onFilterSelected = { onIntent(UserIntent.OnFilterSelected(it)) }
                )
            }

            when (state.status) {
                RequestStatus.LOADING -> {
                    items(5) {
                        OptionItem(title = "", subtitle = "", isLoading = true)
                    }
                }
                RequestStatus.SUCCESS -> {
                    if (state.filteredUsers.isEmpty()) {
                        item {
                            Text(
                                text = "Nenhum usuário encontrado.",
                                style = typography.body,
                                color = colors.textMuted,
                                modifier = Modifier.padding(top = spacing.s4)
                            )
                        }
                    } else {
                        items(state.filteredUsers, key = { it.id }) { user ->
                            OptionItem(
                                title = user.name,
                                subtitle = user.role.displayName,
                                statusLabel = if (user.isActive) "Ativo" else "Inativo",
                                isActive = user.isActive,
                                onClick = { onIntent(UserIntent.OnUserClicked(user)) }
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun FilterSection(
    selectedFilter: UserFilter,
    onFilterSelected: (UserFilter) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(spacing.s2),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            AppChip(
                label = "Todos",
                style = if (selectedFilter == UserFilter.ALL) AppChipStyle.OutlineSelected else AppChipStyle.OutlineUnselected,
                onClick = { onFilterSelected(UserFilter.ALL) }
            )
        }
        item {
            AppChip(
                label = "Normal",
                style = if (selectedFilter == UserFilter.NORMAL) AppChipStyle.OutlineSelected else AppChipStyle.OutlineUnselected,
                onClick = { onFilterSelected(UserFilter.NORMAL) }
            )
        }
        item {
            AppChip(
                label = "Admin",
                style = if (selectedFilter == UserFilter.ADMIN) AppChipStyle.OutlineSelected else AppChipStyle.OutlineUnselected,
                onClick = { onFilterSelected(UserFilter.ADMIN) }
            )
        }
        item {
            AppChip(
                label = "Sem área",
                style = if (selectedFilter == UserFilter.NO_AREA) AppChipStyle.OutlineSelected else AppChipStyle.OutlineUnselected,
                onClick = { onFilterSelected(UserFilter.NO_AREA) }
            )
        }
        item {
            AppChip(
                label = "Inativos",
                style = if (selectedFilter == UserFilter.INACTIVE) AppChipStyle.OutlineSelected else AppChipStyle.OutlineUnselected,
                onClick = { onFilterSelected(UserFilter.INACTIVE) }
            )
        }
    }
}

@Preview
@Composable
fun UserListScreenPreview(
    @PreviewParameter(UserListPreviewParameterProvider::class) state: UserState
) {
    AppPreview {
        UserListContent(
            state = state,
            onIntent = {}
        )
    }
}
