package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.AppMetadataDao
import br.com.minhasfinancas.data.db.AppMetadataEntity
import kotlinx.coroutines.test.runTest
import br.com.minhasfinancas.data.db.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppMetadataRepositoryTest {

    private class FakeDao : AppMetadataDao {
        var stored: AppMetadataEntity? = null
        override suspend fun read(id: Int): AppMetadataEntity? = stored
        override suspend fun upsert(entity: AppMetadataEntity) {
            stored = entity
        }
    }

    @Test
    fun `read retorna nulo quando nao ha registro`() = runTest {
        val repository = AppMetadataRepositoryImpl(FakeDao())
        assertNull(repository.read())
    }

    @Test
    fun `ensureInitialized cria registro na primeira vez`() = runTest {
        val repository = AppMetadataRepositoryImpl(FakeDao())
        val metadata = repository.ensureInitialized()
        assertEquals(AppDatabase.VERSION, metadata.schemaVersion)
    }

    @Test
    fun `ensureInitialized reaproveita registro existente`() = runTest {
        val dao = FakeDao()
        val repository = AppMetadataRepositoryImpl(dao)
        val first = repository.ensureInitialized()
        val second = repository.ensureInitialized()
        assertEquals(first, second)
    }
}
