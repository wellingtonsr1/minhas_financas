package br.com.minhasfinancas.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.com.minhasfinancas.domain.model.Budget
import br.com.minhasfinancas.domain.model.BudgetCategoryLimit
import br.com.minhasfinancas.domain.model.BudgetPeriodType
import br.com.minhasfinancas.domain.model.BudgetStatus

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["status"], name = "index_budgets_status")],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val periodType: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val totalLimitCents: Long,
    val notes: String?,
    val status: String,
    val createdAt: Long,
    val archivedAt: Long?,
)

@Entity(
    tableName = "budget_category_limits",
    foreignKeys = [
        ForeignKey(
            entity = BudgetEntity::class,
            parentColumns = ["id"],
            childColumns = ["budgetId"],
            onUpdate = ForeignKey.NO_ACTION,
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onUpdate = ForeignKey.NO_ACTION,
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["budgetId", "categoryId"], unique = true, name = "index_budget_category_limits_budget_category"),
        Index(value = ["budgetId"], name = "index_budget_category_limits_budgetId"),
        Index(value = ["categoryId"], name = "index_budget_category_limits_categoryId"),
    ],
)
data class BudgetCategoryLimitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val budgetId: Long,
    val categoryId: Long,
    val limitCents: Long,
)

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    name = name,
    periodType = BudgetPeriodType.valueOf(periodType),
    startEpochDay = startEpochDay,
    endEpochDay = endEpochDay,
    totalLimitCents = totalLimitCents,
    notes = notes,
    status = BudgetStatus.valueOf(status),
    createdAt = createdAt,
    archivedAt = archivedAt,
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    name = name,
    periodType = periodType.name,
    startEpochDay = startEpochDay,
    endEpochDay = endEpochDay,
    totalLimitCents = totalLimitCents,
    notes = notes,
    status = status.name,
    createdAt = createdAt,
    archivedAt = archivedAt,
)

fun BudgetCategoryLimitEntity.toDomain(): BudgetCategoryLimit = BudgetCategoryLimit(
    id = id,
    budgetId = budgetId,
    categoryId = categoryId,
    limitCents = limitCents,
)

fun BudgetCategoryLimit.toEntity(): BudgetCategoryLimitEntity = BudgetCategoryLimitEntity(
    id = id,
    budgetId = budgetId,
    categoryId = categoryId,
    limitCents = limitCents,
)