package br.com.minhasfinancas.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppMetadataEntity::class,
        AccountEntity::class,
        TransferEntity::class,
        LedgerEntryEntity::class,
        CategoryEntity::class,
        CreditCardEntity::class,
        CardInvoiceEntity::class,
        CardPurchaseEntity::class,
        CardInstallmentEntity::class,
        CardPaymentEntity::class,
        BudgetEntity::class,
        BudgetCategoryLimitEntity::class,
        PlanningSettingsEntity::class,
        MonthlyReserveEntity::class,
    ],
    version = 8,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appMetadataDao(): AppMetadataDao
    abstract fun accountDao(): AccountDao
    abstract fun transferDao(): TransferDao
    abstract fun ledgerEntryDao(): LedgerEntryDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun cardDao(): CardDao
    abstract fun budgetDao(): BudgetDao
    abstract fun planningDao(): PlanningDao

    companion object {
        const val NAME = "minhas_financas.db"
        const val VERSION = 8
    }
}
