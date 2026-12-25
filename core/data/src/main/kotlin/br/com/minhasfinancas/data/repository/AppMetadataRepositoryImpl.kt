package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.AppDatabase
import br.com.minhasfinancas.data.db.AppMetadataDao
import br.com.minhasfinancas.data.db.AppMetadataEntity
import br.com.minhasfinancas.domain.model.AppMetadata
import br.com.minhasfinancas.domain.repository.AppMetadataRepository
import javax.inject.Inject

class AppMetadataRepositoryImpl @Inject constructor(
    private val dao: AppMetadataDao,
) : AppMetadataRepository {

    override suspend fun read(): AppMetadata? = dao.read()?.toDomain()

    override suspend fun ensureInitialized(): AppMetadata {
        val existing = dao.read()
        if (existing != null) return existing.toDomain()

        val created = AppMetadataEntity(
            schemaVersion = AppDatabase.VERSION,
            createdAt = System.currentTimeMillis(),
        )
        dao.upsert(created)
        return created.toDomain()
    }
}

private fun AppMetadataEntity.toDomain(): AppMetadata = AppMetadata(
    schemaVersion = schemaVersion,
    createdAt = createdAt,
)
