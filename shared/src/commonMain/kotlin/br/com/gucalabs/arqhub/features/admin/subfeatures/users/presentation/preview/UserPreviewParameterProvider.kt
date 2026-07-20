package br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserDetailState
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFilter
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFormState
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFormStep
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserState
import br.com.gucalabs.arqhub.features.home.domain.model.Farm

class UserListPreviewParameterProvider : PreviewParameterProvider<UserState> {
    private val users = listOf(
        User("1", "João Victor", "joao.victor@epsilon.com", UserRole.USER, true),
        User("2", "Caio Gonçalves", "caio@epsilon.com", UserRole.ADMIN, true),
        User("3", "Admin Sistema", "admin@epsilon.com", UserRole.SUPER_ADMIN, true),
        User("4", "Usuário Inativo", "inativo@epsilon.com", UserRole.USER, false)
    )

    override val values = sequenceOf(
        UserState(status = RequestStatus.SUCCESS, users = users, filteredUsers = users),
        UserState(status = RequestStatus.LOADING),
        UserState(status = RequestStatus.ERROR, error = "Erro ao carregar usuários"),
        UserState(status = RequestStatus.SUCCESS, users = users, filteredUsers = emptyList(), searchQuery = "Ninguém")
    )
}

class UserDetailPreviewParameterProvider : PreviewParameterProvider<UserDetailState> {
    private val user = User("1", "João Victor", "joao.victor@epsilon.com", UserRole.USER, true)
    private val farms = listOf(
        Farm("1", "Fazenda Primavera", 0.0, 0.0),
        Farm("2", "Fazenda Sol Nascente", 0.0, 0.0)
    )

    override val values = sequenceOf(
        UserDetailState(
            user = user,
            userStatus = RequestStatus.SUCCESS,
            userFarms = farms,
            farmsStatus = RequestStatus.SUCCESS
        ),
        UserDetailState(userStatus = RequestStatus.LOADING),
        UserDetailState(userStatus = RequestStatus.ERROR, userError = "Usuário não encontrado")
    )
}

class UserFormPreviewParameterProvider : PreviewParameterProvider<UserFormState> {
    private val farms = listOf(
        Farm("1", "Fazenda Primavera", 0.0, 0.0),
        Farm("2", "Fazenda Sol Nascente", 0.0, 0.0),
        Farm("3", "Estância Bela Vista", 0.0, 0.0)
    )

    override val values = sequenceOf(
        UserFormState(currentStep = UserFormStep.BASIC_INFO),
        UserFormState(
            currentStep = UserFormStep.ACCESS_PROFILE,
            name = "Novo Usuário",
            email = "novo@email.com"
        ),
        UserFormState(
            currentStep = UserFormStep.AREAS,
            availableFarms = farms,
            farmsStatus = RequestStatus.SUCCESS
        ),
        UserFormState(
            currentStep = UserFormStep.REVIEW,
            name = "João Victor",
            email = "joao.victor@epsilon.com",
            phone = "11999999999",
            selectedRole = UserRole.USER,
            availableFarms = farms,
            selectedFarmsIds = setOf("1", "2")
        )
    )
}
