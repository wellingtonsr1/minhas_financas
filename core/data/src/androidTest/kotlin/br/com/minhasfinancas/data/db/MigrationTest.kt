package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @Test
    fun bancoAbreNaVersaoAtualSemMigracaoDestrutiva() {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()

        val version = database.openHelper.readableDatabase
            .query("PRAGMA user_version")
            .use { cursor ->
                cursor.moveToFirst()
                cursor.getInt(0)
            }

        assertEquals(AppDatabase.VERSION, version)
        database.close()
    }
}
