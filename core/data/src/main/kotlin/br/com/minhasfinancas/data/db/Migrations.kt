package br.com.minhasfinancas.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Cria as tabelas financeiras. Preserva `app_metadata`.
 * Não usar fallback destrutivo.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `accounts` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `institution` TEXT,
                `initialBalanceCents` INTEGER NOT NULL,
                `initialBalanceEpochDay` INTEGER NOT NULL,
                `colorArgb` INTEGER NOT NULL,
                `iconKey` TEXT NOT NULL,
                `description` TEXT,
                `status` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `archivedAt` INTEGER
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_accounts_status` ON `accounts` (`status`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_accounts_name` ON `accounts` (`name`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transfers` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `requestId` TEXT NOT NULL,
                `fromAccountId` INTEGER NOT NULL,
                `toAccountId` INTEGER NOT NULL,
                `amountCents` INTEGER NOT NULL,
                `occurredOnEpochDay` INTEGER NOT NULL,
                `description` TEXT,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`fromAccountId`) REFERENCES `accounts`(`id`)
                    ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(`toAccountId`) REFERENCES `accounts`(`id`)
                    ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_transfers_request_id` " +
                "ON `transfers` (`requestId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transfers_from_account_id` " +
                "ON `transfers` (`fromAccountId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transfers_to_account_id` " +
                "ON `transfers` (`toAccountId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transfers_date` " +
                "ON `transfers` (`occurredOnEpochDay`)",
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ledger_entries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `accountId` INTEGER NOT NULL,
                `kind` TEXT NOT NULL,
                `amountCents` INTEGER NOT NULL,
                `occurredOnEpochDay` INTEGER NOT NULL,
                `description` TEXT,
                `transferId` INTEGER,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`accountId`) REFERENCES `accounts`(`id`)
                    ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(`transferId`) REFERENCES `transfers`(`id`)
                    ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_ledger_account_date` " +
                "ON `ledger_entries` (`accountId`, `occurredOnEpochDay`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_ledger_transfer_id` " +
                "ON `ledger_entries` (`transferId`)",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_ledger_transfer_account` " +
                "ON `ledger_entries` (`transferId`, `accountId`)",
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `categories` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `parentId` INTEGER,
                `colorArgb` INTEGER NOT NULL,
                `iconKey` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `sortOrder` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `archivedAt` INTEGER,
                FOREIGN KEY(`parentId`) REFERENCES `categories`(`id`)
                    ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_type_status` ON `categories` (`type`, `status`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_parentId` ON `categories` (`parentId`)")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ledger_entries_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `accountId` INTEGER NOT NULL,
                `kind` TEXT NOT NULL,
                `amountCents` INTEGER NOT NULL,
                `occurredOnEpochDay` INTEGER NOT NULL,
                `description` TEXT,
                `transferId` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `categoryId` INTEGER,
                `settledOnEpochDay` INTEGER,
                `notes` TEXT,
                `status` TEXT NOT NULL DEFAULT 'SETTLED',
                `updatedAt` INTEGER,
                `cancelledAt` INTEGER,
                FOREIGN KEY(`accountId`) REFERENCES `accounts`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(`transferId`) REFERENCES `transfers`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO `ledger_entries_new` (
                `id`, `accountId`, `kind`, `amountCents`, `occurredOnEpochDay`,
                `description`, `transferId`, `createdAt`, `status`
            )
            SELECT
                `id`, `accountId`, `kind`, `amountCents`, `occurredOnEpochDay`,
                `description`, `transferId`, `createdAt`, 'SETTLED'
            FROM `ledger_entries`
            """.trimIndent(),
        )
        db.execSQL("DROP TABLE `ledger_entries`")
        db.execSQL("ALTER TABLE `ledger_entries_new` RENAME TO `ledger_entries`")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_account_date` ON `ledger_entries` (`accountId`, `occurredOnEpochDay`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_transfer_id` ON `ledger_entries` (`transferId`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_ledger_transfer_account` ON `ledger_entries` (`transferId`, `accountId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_category_id` ON `ledger_entries` (`categoryId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_status` ON `ledger_entries` (`status`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_date` ON `ledger_entries` (`occurredOnEpochDay`)")

        db.execSQL("ALTER TABLE `transfers` ADD COLUMN `status` TEXT NOT NULL DEFAULT 'SETTLED'")
        db.execSQL("ALTER TABLE `transfers` ADD COLUMN `notes` TEXT")
        db.execSQL("ALTER TABLE `transfers` ADD COLUMN `updatedAt` INTEGER")
        db.execSQL("ALTER TABLE `transfers` ADD COLUMN `cancelledAt` INTEGER")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `budgets` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `periodType` TEXT NOT NULL,
                `startEpochDay` INTEGER NOT NULL,
                `endEpochDay` INTEGER NOT NULL,
                `totalLimitCents` INTEGER NOT NULL,
                `notes` TEXT,
                `status` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `archivedAt` INTEGER
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budgets_status` ON `budgets` (`status`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `budget_category_limits` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `budgetId` INTEGER NOT NULL,
                `categoryId` INTEGER NOT NULL,
                `limitCents` INTEGER NOT NULL,
                FOREIGN KEY(`budgetId`) REFERENCES `budgets`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`)
                    ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_budget_category_limits_budget_category` ON `budget_category_limits` (`budgetId`, `categoryId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_category_limits_budgetId` ON `budget_category_limits` (`budgetId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_category_limits_categoryId` ON `budget_category_limits` (`categoryId`)")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `monthly_reserves` (
                `yearMonth` TEXT NOT NULL,
                `reserveCents` INTEGER NOT NULL,
                PRIMARY KEY(`yearMonth`)
            )
            """.trimIndent(),
        )
        // Preserva a reserva única da v7 como reserva do mês corrente.
        val currentYearMonth = java.time.YearMonth.now().toString()
        db.execSQL(
            """
            INSERT OR REPLACE INTO `monthly_reserves` (`yearMonth`, `reserveCents`)
            SELECT ?, `monthlyReserveCents` FROM `planning_settings` WHERE `id` = 1
            """.trimIndent(),
            arrayOf(currentYearMonth),
        )
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `planning_settings` (
                `id` INTEGER NOT NULL,
                `monthlyReserveCents` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `credit_cards` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `institution` TEXT NOT NULL,
                `brand` TEXT NOT NULL,
                `totalLimitCents` INTEGER NOT NULL,
                `closingDay` INTEGER NOT NULL,
                `dueDay` INTEGER NOT NULL,
                `colorArgb` INTEGER NOT NULL,
                `iconKey` TEXT NOT NULL,
                `description` TEXT,
                `status` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `archivedAt` INTEGER
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_credit_cards_status` ON `credit_cards` (`status`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `card_invoices` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `cardId` INTEGER NOT NULL,
                `referenceYearMonth` TEXT NOT NULL,
                `closingEpochDay` INTEGER NOT NULL,
                `dueEpochDay` INTEGER NOT NULL,
                `status` TEXT NOT NULL,
                `paidCents` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`cardId`) REFERENCES `credit_cards`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_card_invoices_card_ym` ON `card_invoices` (`cardId`, `referenceYearMonth`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `card_purchases` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `cardId` INTEGER NOT NULL,
                `categoryId` INTEGER NOT NULL,
                `description` TEXT NOT NULL,
                `merchant` TEXT,
                `totalAmountCents` INTEGER NOT NULL,
                `installmentsCount` INTEGER NOT NULL,
                `purchaseEpochDay` INTEGER NOT NULL,
                `notes` TEXT,
                `status` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`cardId`) REFERENCES `credit_cards`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_card_purchases_card` ON `card_purchases` (`cardId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_card_purchases_category` ON `card_purchases` (`categoryId`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `card_installments` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `purchaseId` INTEGER NOT NULL,
                `invoiceId` INTEGER NOT NULL,
                `installmentNumber` INTEGER NOT NULL,
                `totalInstallments` INTEGER NOT NULL,
                `amountCents` INTEGER NOT NULL,
                `status` TEXT NOT NULL,
                FOREIGN KEY(`purchaseId`) REFERENCES `card_purchases`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(`invoiceId`) REFERENCES `card_invoices`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_card_installments_purchase` ON `card_installments` (`purchaseId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_card_installments_invoice` ON `card_installments` (`invoiceId`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `card_payments` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `invoiceId` INTEGER NOT NULL,
                `accountId` INTEGER NOT NULL,
                `ledgerEntryId` INTEGER NOT NULL,
                `amountCents` INTEGER NOT NULL,
                `paymentEpochDay` INTEGER NOT NULL,
                `notes` TEXT,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`invoiceId`) REFERENCES `card_invoices`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(`accountId`) REFERENCES `accounts`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(`ledgerEntryId`) REFERENCES `ledger_entries`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_card_payments_invoice` ON `card_payments` (`invoiceId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_card_payments_account` ON `card_payments` (`accountId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_card_payments_ledger` ON `card_payments` (`ledgerEntryId`)")
    }
}
