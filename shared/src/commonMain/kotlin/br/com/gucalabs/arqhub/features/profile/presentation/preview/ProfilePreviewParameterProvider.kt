package br.com.gucalabs.arqhub.features.profile.presentation.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User
import br.com.gucalabs.arqhub.features.profile.presentation.viewmodel.ProfileState

class ProfilePreviewParameterProvider : PreviewParameterProvider<ProfileState> {
    override val values = sequenceOf(
        ProfileState(
            status = RequestStatus.SUCCESS,
            user = User(
                id = "1",
                name = "João Victor",
                email = "joao.victor@epsilon.com",
                role = UserRole.USER,
                isActive = true
            )
        ),
        ProfileState(status = RequestStatus.LOADING),
        ProfileState(status = RequestStatus.ERROR, error = "Erro ao carregar perfil")
    )
}
