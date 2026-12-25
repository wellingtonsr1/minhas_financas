package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThreadingTest {

    @Test
    fun escritaELeituraRodamForaDaThreadPrincipal() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        val dao = database.appMetadataDao()

        withContext(Dispatchers.Default) {
            dao.upsert(AppMetadataEntity(schemaVersion = 1, createdAt = 1L))
            assertEquals(1, dao.read()?.schemaVersion)
        }

        database.close()
    }
}
