package br.com.minhasfinancas.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Query(
        """
        SELECT a.*, a.initialBalanceCents + COALESCE(
            (SELECT SUM(l.amountCents) FROM ledger_entries l WHERE l.accountId = a.id AND l.status = 'SETTLED'), 0
        ) AS balanceCents
        FROM accounts a
        """,
    )
    fun observeSummaries(): Flow<List<AccountWithBalanceRow>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    fun observeById(id: Long): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getById(id: Long): AccountEntity?

    @Insert
    suspend fun insert(entity: AccountEntity): Long

    @Update
    suspend fun update(entity: AccountEntity)

    @Query("UPDATE accounts SET status = 'ARCHIVED', archivedAt = :archivedAt WHERE id = :id")
    suspend fun archive(id: Long, archivedAt: Long)

    @Query("UPDATE accounts SET status = 'ACTIVE', archivedAt = NULL WHERE id = :id")
    suspend fun reactivate(id: Long)

    @Query(
        """
        SELECT COUNT(*) FROM accounts
        WHERE status = 'ACTIVE'
          AND LOWER(TRIM(name)) = LOWER(TRIM(:name))
          AND LOWER(TRIM(IFNULL(institution, ''))) = LOWER(TRIM(IFNULL(:institution, '')))
          AND (:excludeId IS NULL OR id <> :excludeId)
        """,
    )
    suspend fun countDuplicate(name: String, institution: String?, excludeId: Long?): Int
}
