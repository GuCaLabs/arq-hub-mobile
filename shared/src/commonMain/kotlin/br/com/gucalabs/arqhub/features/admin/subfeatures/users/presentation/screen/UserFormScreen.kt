package br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.presentation.components.AppAlert
import br.com.gucalabs.arqhub.core.presentation.components.AppAlertType
import br.com.gucalabs.arqhub.core.presentation.components.AppButton
import br.com.gucalabs.arqhub.core.presentation.components.AppButtonStyle
import br.com.gucalabs.arqhub.core.presentation.components.AppCheckbox
import br.com.gucalabs.arqhub.core.presentation.components.AppRadioButton
import br.com.gucalabs.arqhub.core.presentation.components.AppTextField
import br.com.gucalabs.arqhub.core.presentation.components.AppTopBarStyle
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
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.preview.UserFormPreviewParameterProvider
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFormEffect
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFormIntent
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFormState
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFormStep
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFormViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UserFormScreen(
    onBack: () -> Unit,
    topBarStateManager: TopBarStateManager = koinInject(),
    viewModel: UserFormViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                UserFormEffect.NavigateBack -> onBack()
            }
        }
    }

    LaunchedEffect(state.currentStep) {
        topBarStateManager.updateConfig(
            TopBarConfig(
                isVisible = true,
                style = AppTopBarStyle.Stepper,
                navigationIcon = icons.chevronLeft,
                onNavigationClick = {
                    if (state.currentStep == UserFormStep.BASIC_INFO) {
                        onBack()
                    } else {
                        viewModel.onIntent(UserFormIntent.OnBackClicked)
                    }
                },
                currentStep = state.currentStep.stepNumber,
                totalSteps = 4
            )
        )
    }

    UserFormContent(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
private fun UserFormContent(
    state: UserFormState,
    onIntent: (UserFormIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (state.currentStep) {
                UserFormStep.BASIC_INFO -> BasicInfoStep(state = state, onIntent = onIntent)
                UserFormStep.ACCESS_PROFILE -> AccessProfileStep(state = state, onIntent = onIntent)
                UserFormStep.AREAS -> AreasStep(state = state, onIntent = onIntent)
                UserFormStep.REVIEW -> ReviewStep(state = state, onIntent = onIntent)
            }
        }

        // Footer Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background)
                .border(width = 1.dp, color = colors.light)
                .padding(all = spacing.s4),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.s4)
        ) {
            if (state.currentStep == UserFormStep.AREAS) {
                AppAlert(
                    body = "Caso nenhuma área seja selecionada, o usuário terá acesso a todas as áreas da conta.",
                    type = AppAlertType.INFO,
                    icon = icons.info
                )
            }
            
            AppButton(
                text = if (state.currentStep == UserFormStep.REVIEW) "Concluir cadastro" else "Próximo",
                onClick = { 
                    if (state.currentStep == UserFormStep.REVIEW) {
                        onIntent(UserFormIntent.OnSubmitClicked)
                    } else {
                        onIntent(UserFormIntent.OnNextClicked)
                    }
                },
                isLoading = state.submissionStatus == RequestStatus.LOADING,
                enabled = when (state.currentStep) {
                    UserFormStep.BASIC_INFO -> state.isBasicInfoValid
                    UserFormStep.ACCESS_PROFILE -> state.isAccessProfileValid
                    UserFormStep.AREAS -> state.isAreasValid
                    else -> true
                },
                style = if (when (state.currentStep) {
                        UserFormStep.BASIC_INFO -> state.isBasicInfoValid
                        UserFormStep.ACCESS_PROFILE -> state.isAccessProfileValid
                        UserFormStep.AREAS -> state.isAreasValid
                        else -> true
                    }) AppButtonStyle.Primary else AppButtonStyle.Tonal
            )
        }
    }
}

@Composable
private fun BasicInfoStep(
    state: UserFormState,
    onIntent: (UserFormIntent) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.s4),
        contentPadding = PaddingValues(top = spacing.s4),
        verticalArrangement = Arrangement.spacedBy(spacing.s4)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s2)) {
                Text(
                    text = "Informações básicas",
                    style = typography.titleSemiBold,
                    color = colors.onBackground
                )
                Text(
                    text = "Informe os dados de contato do usuário.",
                    style = typography.body,
                    color = colors.textMuted
                )
            }
        }

        item {
            AppTextField(
                value = state.name,
                onValueChange = { onIntent(UserFormIntent.OnNameChanged(it)) },
                label = "Nome",
                placeholder = "Ex: João Silva",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            AppTextField(
                value = state.email,
                onValueChange = { onIntent(UserFormIntent.OnEmailChanged(it)) },
                label = "E-mail",
                placeholder = "Ex: joao@email.com",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            AppTextField(
                value = state.phone,
                onValueChange = { onIntent(UserFormIntent.OnPhoneChanged(it)) },
                label = "Celular",
                placeholder = "(00) 00000-0000",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            AppTextField(
                value = state.password,
                onValueChange = { onIntent(UserFormIntent.OnPasswordChanged(it)) },
                label = "Senha inicial",
                placeholder = "Digite a senha",
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            AppTextField(
                value = state.passwordConfirmation,
                onValueChange = { onIntent(UserFormIntent.OnPasswordConfirmationChanged(it)) },
                label = "Confirme a senha",
                placeholder = "Confirme a senha",
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AccessProfileStep(
    state: UserFormState,
    onIntent: (UserFormIntent) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.s4),
        contentPadding = PaddingValues(top = spacing.s4),
        verticalArrangement = Arrangement.spacedBy(spacing.s4)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s2)) {
                Text(
                    text = "Perfil de acesso",
                    style = typography.titleSemiBold,
                    color = colors.onBackground
                )
                Text(
                    text = "Defina o nível de acesso do usuário ao sistema.",
                    style = typography.body,
                    color = colors.textMuted
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s3)) {
                AppRadioButton(
                    selected = state.selectedRole == UserRole.SUPER_ADMIN,
                    onClick = { onIntent(UserFormIntent.OnRoleSelected(UserRole.SUPER_ADMIN)) },
                    title = "Admin",
                    subtitle = "Acesso total a todas as funcionalidades e gestões."
                )
                AppRadioButton(
                    selected = state.selectedRole == UserRole.ADMIN,
                    onClick = { onIntent(UserFormIntent.OnRoleSelected(UserRole.ADMIN)) },
                    title = "Gestor",
                    subtitle = "Pode gerenciar áreas e visualizar relatórios."
                )
                AppRadioButton(
                    selected = state.selectedRole == UserRole.USER,
                    onClick = { onIntent(UserFormIntent.OnRoleSelected(UserRole.USER)) },
                    title = "Operador",
                    subtitle = "Acesso limitado a operação das estações."
                )
            }
        }
    }
}

@Composable
private fun AreasStep(
    state: UserFormState,
    onIntent: (UserFormIntent) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.s4),
        contentPadding = PaddingValues(top = spacing.s4),
        verticalArrangement = Arrangement.spacedBy(spacing.s4)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s2)) {
                Text(
                    text = "Áreas de monitoramento",
                    style = typography.titleSemiBold,
                    color = colors.onBackground
                )
                Text(
                    text = "Selecione as áreas que o usuário poderá acessar.",
                    style = typography.body,
                    color = colors.textMuted
                )
            }
        }

        item {
            AppTextField(
                value = state.farmsSearchQuery,
                onValueChange = { onIntent(UserFormIntent.OnFarmSearchQueryChanged(it)) },
                placeholder = "Buscar por nome ou e-mail",
                leadingIcon = icons.search,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (state.farmsStatus == RequestStatus.LOADING) {
            items(5) {
                AppCheckbox(
                    checked = false,
                    onCheckedChange = {},
                    label = "",
                    loading = true
                )
            }
        } else {
            items(state.filteredFarms, key = { it.id }) { farm ->
                AppCheckbox(
                    checked = state.selectedFarmsIds.contains(farm.id),
                    onCheckedChange = { onIntent(UserFormIntent.OnFarmToggle(farm.id)) },
                    label = farm.name
                )
            }
        }
    }
}

@Composable
private fun ReviewStep(
    state: UserFormState,
    onIntent: (UserFormIntent) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.s4),
        contentPadding = PaddingValues(top = spacing.s4),
        verticalArrangement = Arrangement.spacedBy(spacing.s4)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s2)) {
                Text(
                    text = "Revisão",
                    style = typography.titleSemiBold,
                    color = colors.onBackground
                )
                Text(
                    text = "Revise as informações antes de concluir o cadastro.",
                    style = typography.body,
                    color = colors.textMuted
                )
            }
        }

        item {
            OptionItem(
                title = state.name,
                subtitle = state.selectedRole?.displayName ?: "Operador",
                isActive = true,
                statusLabel = "Ativo",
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
                        value = state.email,
                        icon = icons.mail
                    )
                    InformationItem(
                        label = "Telefone",
                        value = state.phone,
                        icon = icons.call
                    )
                    InformationItem(
                        label = "Perfil",
                        value = state.selectedRole?.displayName ?: "Operador",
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
                
                if (state.selectedFarmsIds.isEmpty()) {
                    Text(
                        text = "Todas as áreas da conta",
                        style = typography.small,
                        color = colors.textMuted
                    )
                } else {
                    state.selectedFarms.forEach { farm ->
                        CardButton(
                            modifier = Modifier.fillMaxWidth(),
                            title = farm.name,
                            subtitle = "Fazenda",
                            icon = icons.plantOutline,
                            onClick = {}
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun UserFormScreenPreview(
    @PreviewParameter(UserFormPreviewParameterProvider::class) state: UserFormState
) {
    AppPreview {
        UserFormContent(
            state = state,
            onIntent = {}
        )
    }
}
