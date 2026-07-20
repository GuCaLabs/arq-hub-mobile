package br.com.gucalabs.arqhub.features.home.presentation.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.home.domain.model.Farm
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.FarmSelectionState
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.HomeState

data class HomePreviewState(
    val state: HomeState,
    val userName: String = "Caioba",
    val userEmail: String = "caio@epsilon.com"
)

class HomePreviewParameterProvider : PreviewParameterProvider<HomePreviewState> {
    override val values = sequenceOf(
        HomePreviewState(
            state = HomeState(
                status = RequestStatus.SUCCESS,
                farms = listOf(
                    Farm("1", "Fazenda Primavera", -23.5505, -46.6333),
                    Farm("2", "Fazenda Sol Nascente", -23.5505, -46.6333)
                ),
                selectedFarm = Farm("1", "Fazenda Primavera", -23.5505, -46.6333)
            )
        ),
        HomePreviewState(
            state = HomeState(status = RequestStatus.LOADING)
        ),
        HomePreviewState(
            state = HomeState(status = RequestStatus.ERROR, error = "Erro ao carregar dados")
        )
    )
}

class FarmSelectionPreviewParameterProvider : PreviewParameterProvider<FarmSelectionState> {
    private val farms = listOf(
        Farm("1", "Área de Monitoramento Samarco 1387", 0.0, 0.0),
        Farm("2", "Fazenda Santo Antônio", 0.0, 0.0),
        Farm("3", "Fazendo Alto do Beleza", 0.0, 0.0),
        Farm("4", "Fazenda Bonanza", 0.0, 0.0),
        Farm("5", "Fazenda Almeida", 0.0, 0.0),
        Farm("6", "Ponto de Monitoramento Vale VA25", 0.0, 0.0)
    )

    override val values = sequenceOf(
        FarmSelectionState(
            status = RequestStatus.SUCCESS,
            farms = farms,
            filteredFarms = farms,
            selectedFarm = farms.first()
        ),
        FarmSelectionState(
            status = RequestStatus.LOADING
        ),
        FarmSelectionState(
            status = RequestStatus.ERROR,
            error = "Não foi possível carregar as áreas."
        ),
        FarmSelectionState(
            status = RequestStatus.SUCCESS,
            farms = farms,
            filteredFarms = emptyList(),
            searchQuery = "Fazenda Inexistente"
        )
    )
}
