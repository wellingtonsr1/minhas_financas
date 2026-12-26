package br.com.minhasfinancas.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Insert
    suspend fun insertBudget(entity: BudgetEntity): Long

    @Insert
    suspend fun insertLimits(entities: List<BudgetCategoryLimitEntity>)

    @Query("SELECT * FROM budgets WHERE id = :id")
    fun observeById(id: Long): Flow<BudgetEntity?>

    @Query("SELECT * FROM budgets WHERE id = :id")
    suspend fun getById(id: Long): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE (:status IS NULL OR status = :status) ORDER BY createdAt DESC")
    fun observeAll(status: String?): Flow<List<BudgetEntity>>

    @Update
    suspend fun updateBudget(entity: BudgetEntity)

    @Query("DELETE FROM budget_category_limits WHERE budgetId = :budgetId")
    suspend fun deleteLimitsByBudget(budgetId: Long)

    @Query("UPDATE budgets SET status = 'ARCHIVED', archivedAt = :archivedAt WHERE id = :id")
    suspend fun archive(id: Long, archivedAt: Long)

    @Query("SELECT * FROM budget_category_limits WHERE budgetId = :budgetId")
    suspend fun getLimitsByBudget(budgetId: Long): List<BudgetCategoryLimitEntity>

    @Transaction
    suspend fun replaceLimits(budgetId: Long, entities: List<BudgetCategoryLimitEntity>) {
        deleteLimitsByBudget(budgetId)
        if (entities.isNotEmpty()) insertLimits(entities)
    }
}