package br.com.minhasfinancas.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppMetadataEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appMetadataDao(): AppMetadataDao

    companion object {
        const val NAME = "minhas_financas.db"
        const val VERSION = 1
    }
}
