package br.com.minhasfinancas.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppMetadataEntity::class,
        AccountEntity::class,
        TransferEntity::class,
        LedgerEntryEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appMetadataDao(): AppMetadataDao
    abstract fun accountDao(): AccountDao
    abstract fun transferDao(): TransferDao
    abstract fun ledgerEntryDao(): LedgerEntryDao

    companion object {
        const val NAME = "minhas_financas.db"
        const val VERSION = 2
    }
}
