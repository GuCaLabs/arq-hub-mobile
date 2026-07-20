package br.com.gucalabs.arqhub.features.login.presentation.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.login.presentation.viewmodel.LoginState

class LoginPreviewParameterProvider : PreviewParameterProvider<LoginState> {
    override val values = sequenceOf(
        LoginState(), // Idle
        LoginState(email = "test@epsilon.com", password = "password123"), // Form filled
        LoginState(status = RequestStatus.LOADING), // Loading
        LoginState(status = RequestStatus.ERROR, error = "Credenciais inválidas") // Error
    )
}
