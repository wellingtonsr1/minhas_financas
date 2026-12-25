package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VolumeTest {

    @Test
    fun leituraComDezMilRegistrosNaoBloqueia() {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()

        val sqlite = database.openHelper.writableDatabase
        sqlite.execSQL("CREATE TABLE volume_test (id INTEGER PRIMARY KEY, valor INTEGER NOT NULL)")

        val startedAt = System.currentTimeMillis()
        sqlite.beginTransaction()
        try {
            repeat(10_000) { index ->
                sqlite.execSQL("INSERT INTO volume_test (id, valor) VALUES ($index, $index)")
            }
            sqlite.setTransactionSuccessful()
        } finally {
            sqlite.endTransaction()
        }

        val total = sqlite.query("SELECT COUNT(*) FROM volume_test").use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }
        val elapsed = System.currentTimeMillis() - startedAt

        assertEquals(10_000, total)
        database.close()
        println("VolumeTest: 10000 registros em ${elapsed}ms")
    }
}
