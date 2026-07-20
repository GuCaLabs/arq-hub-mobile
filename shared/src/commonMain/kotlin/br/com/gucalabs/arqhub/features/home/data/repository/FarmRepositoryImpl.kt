package br.com.gucalabs.arqhub.features.home.data.repository

import br.com.gucalabs.arqhub.core.data.network.util.toAppFailure
import br.com.gucalabs.arqhub.features.home.data.service.FarmService
import br.com.gucalabs.arqhub.features.home.domain.model.Farm
import br.com.gucalabs.arqhub.features.home.domain.repository.FarmRepository

class FarmRepositoryImpl(
    private val farmService: FarmService
) : FarmRepository {
    override suspend fun getFarms(): Result<List<Farm>> =
        try {
            val response = farmService.getFarms()
            val farms = response.map {
                Farm(
                    id = it.id,
                    name = it.name,
                    latitude = it.latitude ?: 0.0,
                    longitude = it.longitude ?: 0.0
                )
            }
            Result.success(farms)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }
}
