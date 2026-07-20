package br.com.gucalabs.arqhub.features.admin.presentation.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import br.com.gucalabs.arqhub.features.admin.presentation.viewmodel.AdminState

class AdminPreviewParameterProvider : PreviewParameterProvider<AdminState> {
    override val values = sequenceOf(
        AdminState(areasCount = 16, usersCount = 32, stationsCount = 10),
        AdminState(areasCount = 0, usersCount = 1, stationsCount = 0)
    )
}
