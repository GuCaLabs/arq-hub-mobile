package br.com.gucalabs.arqhub.core.presentation.state

import androidx.compose.ui.graphics.vector.ImageVector
import br.com.gucalabs.arqhub.core.presentation.components.AppTopBarStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TopBarConfig(
    val isVisible: Boolean = false,
    val title: String? = null,
    val style: AppTopBarStyle = AppTopBarStyle.Primary,
    val navigationIcon: ImageVector? = null,
    val onNavigationClick: (() -> Unit)? = null,
    val actionIcon: ImageVector? = null,
    val onActionClick: (() -> Unit)? = null,
    val currentStep: Int = 0,
    val totalSteps: Int = 0
)

class TopBarStateManager {
    private val _config = MutableStateFlow(TopBarConfig())
    val config = _config.asStateFlow()

    fun updateConfig(newConfig: TopBarConfig) {
        _config.value = newConfig
    }

    fun setVisibility(visible: Boolean) {
        _config.update { it.copy(isVisible = visible) }
    }

    fun hide() {
        _config.update { it.copy(isVisible = false) }
    }
}
