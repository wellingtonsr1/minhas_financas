package br.com.minhasfinancas.domain.model

data class Budget(
    val id: Long = 0L,
    val name: String,
    val periodType: BudgetPeriodType,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val totalLimitCents: Long,
    val notes: String? = null,
    val status: BudgetStatus = BudgetStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis(),
    val archivedAt: Long? = null,
)

data class BudgetDraft(
    val name: String,
    val periodType: BudgetPeriodType,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val totalLimitCents: Long,
    val notes: String? = null,
    val limits: List<BudgetCategoryLimitDraft> = emptyList(),
)

data class BudgetCategoryLimit(
    val id: Long = 0L,
    val budgetId: Long,
    val categoryId: Long,
    val limitCents: Long,
)

data class BudgetCategoryLimitDraft(
    val categoryId: Long,
    val limitCents: Long,
)

data class CategoryBudgetProgress(
    val categoryId: Long,
    val categoryName: String,
    val limitCents: Long?,
    val spentCents: Long,
    val remainingCents: Long?,
    val consumedPercent: Double,
    val alertLevel: BudgetAlertLevel,
    val hasLimit: Boolean,
)

data class BudgetExecutionSummary(
    val budgetId: Long,
    val totalLimitCents: Long,
    val spentCents: Long,
    val remainingCents: Long,
    val consumedPercent: Double,
    val alertLevel: BudgetAlertLevel,
    val categoryProgress: List<CategoryBudgetProgress>,
)