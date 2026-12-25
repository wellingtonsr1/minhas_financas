package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.AppMetadata

interface AppMetadataRepository {
    suspend fun read(): AppMetadata?
    suspend fun ensureInitialized(): AppMetadata
}
