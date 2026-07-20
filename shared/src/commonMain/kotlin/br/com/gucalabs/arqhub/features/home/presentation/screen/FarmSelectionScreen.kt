package br.com.gucalabs.arqhub.features.home.presentation.screen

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import br.com.gucalabs.arqhub.core.presentation.components.AppFeedbackErrorState
import br.com.gucalabs.arqhub.core.presentation.components.AppTextField
import br.com.gucalabs.arqhub.core.presentation.components.AppTopBar
import br.com.gucalabs.arqhub.core.presentation.components.AppTopBarStyle
import br.com.gucalabs.arqhub.core.presentation.components.OptionItem
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.icons
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography
import br.com.gucalabs.arqhub.features.home.presentation.preview.FarmSelectionPreviewParameterProvider
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.FarmSelectionEffect
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.FarmSelectionIntent
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.FarmSelectionState
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.FarmSelectionViewModel
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FarmSelectionScreen(
    viewModel: FarmSelectionViewModel = koinViewModel(),
    navController: NavController,
    topBarStateManager: TopBarStateManager = koinInject()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        topBarStateManager.setVisibility(visible = false)

        viewModel.effects.collectLatest { effect ->
            when (effect) {
                FarmSelectionEffect.NavigateBack -> {
                    navController.popBackStack()
                }
            }
        }
    }

    FarmSelectionContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBackClick = { navController.popBackStack() }
    )
}

@Composable
private fun FarmSelectionContent(
    state: FarmSelectionState,
    onIntent: (FarmSelectionIntent) -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Top section with green background
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = colors.primary,
                    shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                )
        ) {
            AppTopBar(
                style = AppTopBarStyle.Secondary,
                navigationIcon = icons.chevronLeft,
                onNavigationClick = onBackClick
            )

            // Current selection card
            Box(
                modifier = Modifier
                    .padding(horizontal = spacing.s4)
                    .padding(bottom = spacing.s4)
                    .fillMaxWidth()
                    .background(color = colors.background, shape = AppTheme.shapes.r2)
                    .padding(all = spacing.s4)
            ) {
                Column {
                    Text(text = "Área", style = typography.smallBold)
                    Spacer(modifier = Modifier.size(size = spacing.s1))
                    Text(text = state.selectedFarm?.name ?: "Nenhuma selecionada", style = typography.small)
                }
            }
        }

        when (state.status) {
            RequestStatus.LOADING -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = spacing.s4),
                    verticalArrangement = Arrangement.spacedBy(spacing.s3)
                ) {
                    item {
                        Text(text = "Selecione uma área", style = typography.titleSemiBold)
                        Spacer(modifier = Modifier.height(spacing.s2))
                        Text(
                            text = "Os dados exibidos no aplicativo serão atualizados para a área escolhida.",
                            style = typography.body,
                            color = colors.textMuted
                        )
                        Spacer(modifier = Modifier.height(spacing.s4))
                        AppTextField(
                            value = state.searchQuery,
                            onValueChange = {},
                            placeholder = "Busque pela área",
                            leadingIcon = icons.search,
                            enabled = false
                        )
                        Spacer(modifier = Modifier.height(spacing.s4))
                    }
                    items(6) {
                        OptionItem(
                            title = "",
                            isLoading = true,
                            height = 40.dp
                        )
                    }
                }
            }
            RequestStatus.ERROR -> {
                AppFeedbackErrorState(
                    headerText = "Selecione uma área",
                    title = "Erro ao carregar áreas",
                    subtitle = state.error ?: "Não foi possível carregar as áreas disponíveis.",
                    onActionClick = { onIntent(FarmSelectionIntent.LoadFarms) },
                    actionText = "Tentar novamente"
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = spacing.s4),
                    verticalArrangement = Arrangement.spacedBy(spacing.s3)
                ) {
                    item {
                        Text(text = "Selecione uma área", style = typography.titleSemiBold)
                        Spacer(modifier = Modifier.height(spacing.s2))
                        Text(
                            text = "Os dados exibidos no aplicativo serão atualizados para a área escolhida.",
                            style = typography.body,
                            color = colors.textMuted
                        )
                        Spacer(modifier = Modifier.height(spacing.s4))
                        AppTextField(
                            value = state.searchQuery,
                            onValueChange = { onIntent(FarmSelectionIntent.OnSearchQueryChanged(it)) },
                            placeholder = "Busque pela área",
                            leadingIcon = icons.search
                        )
                        Spacer(modifier = Modifier.height(spacing.s4))
                    }

                    if (state.filteredFarms.isEmpty() && state.status == RequestStatus.SUCCESS) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (state.searchQuery.isEmpty()) "Nenhuma área encontrada." else "Nenhuma área encontrada para \"${state.searchQuery}\"",
                                    style = typography.body,
                                    color = colors.textMuted
                                )
                            }
                        }
                    } else {
                        items(state.filteredFarms) { farm ->
                            OptionItem(
                                title = farm.name,
                                onClick = { onIntent(FarmSelectionIntent.OnFarmSelected(farm)) },
                                height = 40.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun FarmSelectionScreenPreview(
    @PreviewParameter(FarmSelectionPreviewParameterProvider::class) state: FarmSelectionState
) {
    AppPreview {
        FarmSelectionContent(
            state = state,
            onIntent = {},
            onBackClick = {}
        )
    }
}
