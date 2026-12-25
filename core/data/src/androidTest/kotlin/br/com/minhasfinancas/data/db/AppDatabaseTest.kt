package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun criaVersaoAtualELeAppMetadata() = runTest {
        assertEquals(1, AppDatabase.VERSION)
        val dao = database.appMetadataDao()
        dao.upsert(AppMetadataEntity(schemaVersion = 1, createdAt = 100L))
        assertEquals(1, dao.read()?.schemaVersion)
    }
}
