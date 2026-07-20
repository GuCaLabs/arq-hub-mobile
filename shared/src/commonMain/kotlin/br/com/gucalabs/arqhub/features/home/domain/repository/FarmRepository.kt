package br.com.gucalabs.arqhub.features.home.domain.repository

import br.com.gucalabs.arqhub.features.home.domain.model.Farm

interface FarmRepository {
    suspend fun getFarms(): Result<List<Farm>>
}
