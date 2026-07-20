package br.com.gucalabs.arqhub.core.presentation.manager

import br.com.gucalabs.arqhub.core.presentation.components.AppSnackBarType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class SnackBarMessage(
    val message: String,
    val title: String? = null,
    val type: AppSnackBarType = AppSnackBarType.Info
)

class SnackBarManager {
    private val _messages = MutableSharedFlow<SnackBarMessage>()
    val messages = _messages.asSharedFlow()

    suspend fun showMessage(message: String, title: String? = null, type: AppSnackBarType = AppSnackBarType.Info) {
        _messages.emit(SnackBarMessage(message, title, type))
    }
    
    suspend fun showSuccess(message: String, title: String? = "Sucesso") {
        showMessage(message, title, AppSnackBarType.Success)
    }

    suspend fun showError(message: String, title: String? = "Erro") {
        showMessage(message, title, AppSnackBarType.Error)
    }
}
