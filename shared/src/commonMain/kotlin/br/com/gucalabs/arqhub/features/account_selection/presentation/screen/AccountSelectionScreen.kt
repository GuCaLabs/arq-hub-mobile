package br.com.gucalabs.arqhub.features.account_selection.presentation.screen

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import br.com.gucalabs.arqhub.core.presentation.components.AppFeedbackErrorState
import br.com.gucalabs.arqhub.core.presentation.components.AppTextField
import br.com.gucalabs.arqhub.core.presentation.components.OptionItem
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.core.presentation.state.TopBarConfig
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography
import br.com.gucalabs.arqhub.features.account_selection.presentation.preview.AccountSelectionPreviewParameterProvider
import br.com.gucalabs.arqhub.features.account_selection.presentation.viewmodel.AccountSelectionEffect
import br.com.gucalabs.arqhub.features.account_selection.presentation.viewmodel.AccountSelectionIntent
import br.com.gucalabs.arqhub.features.account_selection.presentation.viewmodel.AccountSelectionState
import br.com.gucalabs.arqhub.features.account_selection.presentation.viewmodel.AccountSelectionViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AccountSelectionScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit,
    topBarStateManager: TopBarStateManager = koinInject(),
    viewModel: AccountSelectionViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AccountSelectionEffect.NavigateToHome -> onNavigateToHome()
                AccountSelectionEffect.NavigateToLogin -> onNavigateToLogin()
            }
        }
    }

    LaunchedEffect(Unit) {
        topBarStateManager.updateConfig(
            TopBarConfig(
                isVisible = true,
                navigationIcon = AppTheme.icons.times,
                onNavigationClick = {
                    viewModel.onIntent(AccountSelectionIntent.OnLogoutClicked)
                }
            )
        )
    }

    AccountSelectionContent(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
private fun AccountSelectionContent(
    state: AccountSelectionState,
    onIntent: (AccountSelectionIntent) -> Unit
) {
    val screenTitle = "Acessar como administrador"

    if (state.status == RequestStatus.ERROR) {
        AppFeedbackErrorState(
            headerText = screenTitle,
            title = "Não foi possível carregar as contas",
            actionText = "Tentar novamente",
            onActionClick = {
                onIntent(AccountSelectionIntent.LoadAccounts)
            }
        )
        return
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = spacing.s4)) {
        item {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = screenTitle,
                style = typography.titleSemiBold
            )
            Spacer(modifier = Modifier.size(spacing.s2))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "Selecione uma conta para continuar.",
                style = typography.body.copy(color = colors.textMuted)
            )
            Spacer(modifier = Modifier.size(spacing.s4))
            AppTextField(
                value = state.searchQuery,
                onValueChange = {
                    onIntent(AccountSelectionIntent.OnSearchQueryChanged(it))
                },
                label = null,
                placeholder = "Busque por nome ou e-mail",
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = AppTheme.icons.search,
            )
            Spacer(modifier = Modifier.size(spacing.s4))
        }

        if (state.status == RequestStatus.LOADING) {
            items(5) {
                OptionItem(
                    title = "",
                    subtitle = "",
                    isLoading = true
                )
                Spacer(modifier = Modifier.size(spacing.s2))
            }
        } else {
            items(state.filteredAccounts) { account ->
                OptionItem(
                    title = account.name,
                    subtitle = account.email,
                    statusLabel = account.status,
                    onClick = {
                        onIntent(AccountSelectionIntent.OnAccountSelected(account))
                    }
                )
                Spacer(modifier = Modifier.size(spacing.s2))
            }
        }
    }
}

@Preview
@Composable
fun AccountSelectionScreenPreview(
    @PreviewParameter(AccountSelectionPreviewParameterProvider::class) state: AccountSelectionState
) {
    AppPreview {
        AccountSelectionContent(
            state = state,
            onIntent = {}
        )
    }
}
