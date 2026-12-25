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
