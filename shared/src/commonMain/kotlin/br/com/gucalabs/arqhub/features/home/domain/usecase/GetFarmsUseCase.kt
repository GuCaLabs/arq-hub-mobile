package br.com.gucalabs.arqhub.features.home.domain.usecase

import br.com.gucalabs.arqhub.features.home.domain.repository.FarmRepository

class GetFarmsUseCase(
    private val repository: FarmRepository
) {
    suspend operator fun invoke() = repository.getFarms()
}
