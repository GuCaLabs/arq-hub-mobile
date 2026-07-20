package br.com.gucalabs.arqhub.features.admin.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import br.com.gucalabs.arqhub.core.presentation.state.TopBarConfig
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.features.admin.presentation.components.AdminContent
import br.com.gucalabs.arqhub.features.admin.presentation.preview.AdminPreviewParameterProvider
import br.com.gucalabs.arqhub.features.admin.presentation.viewmodel.AdminIntent
import br.com.gucalabs.arqhub.features.admin.presentation.viewmodel.AdminState
import br.com.gucalabs.arqhub.features.admin.presentation.viewmodel.AdminViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToAddUser: () -> Unit,
    topBarStateManager: TopBarStateManager = koinInject(),
    viewModel: AdminViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        topBarStateManager.updateConfig(
            TopBarConfig(
                isVisible = true,
                navigationIcon = AppTheme.icons.chevronLeft,
                onNavigationClick = onBack
            )
        )
    }

    AdminContent(
        state = state,
        onIntent = { intent ->
            when (intent) {
                AdminIntent.OnBackClicked -> onBack()
                AdminIntent.OnUsersManagementClicked -> onNavigateToUsers()
                AdminIntent.OnCreateUserClicked -> onNavigateToAddUser()
                else -> viewModel.onIntent(intent)
            }
        }
    )
}

@Preview
@Composable
fun AdminScreenPreview(
    @PreviewParameter(AdminPreviewParameterProvider::class) state: AdminState
) {
    AppPreview {
        AdminContent(
            state = state,
            onIntent = {}
        )
    }
}
