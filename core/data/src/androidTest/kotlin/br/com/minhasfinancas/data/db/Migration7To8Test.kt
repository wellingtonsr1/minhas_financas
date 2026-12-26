package br.com.minhasfinancas.data.db

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration7To8Test {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test
    fun migracaoCriaMonthlyReservesECopiaReservaDaV7() {
        helper.createDatabase(DB_NAME, 7).apply {
            execSQL("INSERT INTO planning_settings (id, monthlyReserveCents) VALUES (1, 12345)")
            close()
        }

        val database = helper.runMigrationsAndValidate(DB_NAME, 8, true, MIGRATION_7_8)

        val expectedMonth = YearMonth.now().toString()
        database.query(
            "SELECT reserveCents FROM monthly_reserves WHERE yearMonth = ?",
            arrayOf(expectedMonth),
        ).use { cursor ->
            cursor.moveToFirst()
            assertEquals(12345L, cursor.getLong(0))
        }
    }

    @Test
    fun migracaoSemReservaAntigaCriaTabelaVazia() {
        helper.createDatabase(DB_NAME_EMPTY, 7).apply { close() }

        val database = helper.runMigrationsAndValidate(DB_NAME_EMPTY, 8, true, MIGRATION_7_8)

        database.query("SELECT COUNT(*) FROM monthly_reserves").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
    }

    companion object {
        private const val DB_NAME = "migration-test-7-8.db"
        private const val DB_NAME_EMPTY = "migration-test-7-8-empty.db"
    }
}
