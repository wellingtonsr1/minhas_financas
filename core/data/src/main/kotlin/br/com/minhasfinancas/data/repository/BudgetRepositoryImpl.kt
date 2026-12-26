package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.BudgetCategoryLimitEntity
import br.com.minhasfinancas.data.db.BudgetDao
import br.com.minhasfinancas.data.db.BudgetEntity
import br.com.minhasfinancas.data.db.CardDao
import br.com.minhasfinancas.data.db.CategoryDao
import br.com.minhasfinancas.data.db.LedgerEntryDao
import br.com.minhasfinancas.data.db.toDomain
import br.com.minhasfinancas.data.db.toEntity
import br.com.minhasfinancas.domain.model.Budget
import br.com.minhasfinancas.domain.model.BudgetAlertLevel
import br.com.minhasfinancas.domain.model.BudgetCategoryLimit
import br.com.minhasfinancas.domain.model.BudgetDraft
import br.com.minhasfinancas.domain.model.BudgetExecutionSummary
import br.com.minhasfinancas.domain.model.BudgetStatus
import br.com.minhasfinancas.domain.model.CategoryBudgetProgress
import br.com.minhasfinancas.domain.repository.BudgetRepository
import br.com.minhasfinancas.domain.usecase.BudgetCalculator
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
    private val ledgerEntryDao: LedgerEntryDao,
    private val cardDao: CardDao,
) : BudgetRepository {

    override fun observeAll(status: BudgetStatus?): Flow<List<Budget>> =
        budgetDao.observeAll(status?.name).map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<Budget?> =
        budgetDao.observeById(id).map { it?.toDomain() }

    override suspend fun get(id: Long): Budget? = budgetDao.getById(id)?.toDomain()

    override suspend fun create(draft: BudgetDraft): Long {
        val budgetId = budgetDao.insertBudget(
            Budget(
                name = draft.name,
                periodType = draft.periodType,
                startEpochDay = draft.startEpochDay,
                endEpochDay = draft.endEpochDay,
                totalLimitCents = draft.totalLimitCents,
                notes = draft.notes,
            ).toEntity(),
        )
        val limits = draft.limits.map { l ->
            BudgetCategoryLimit(budgetId = budgetId, categoryId = l.categoryId, limitCents = l.limitCents).toEntity()
        }
        if (limits.isNotEmpty()) budgetDao.insertLimits(limits)
        return budgetId
    }

    override suspend fun update(id: Long, draft: BudgetDraft) {
        val existing = budgetDao.getById(id) ?: return
        budgetDao.updateBudget(
            existing.copy(
                name = draft.name,
                periodType = draft.periodType.name,
                startEpochDay = draft.startEpochDay,
                endEpochDay = draft.endEpochDay,
                totalLimitCents = draft.totalLimitCents,
                notes = draft.notes,
            ),
        )
        val limits = draft.limits.map { l ->
            BudgetCategoryLimit(budgetId = id, categoryId = l.categoryId, limitCents = l.limitCents).toEntity()
        }
        budgetDao.replaceLimits(id, limits)
    }

    override suspend fun archive(id: Long, archivedAt: Long) {
        budgetDao.archive(id, archivedAt)
    }

    override suspend fun duplicate(sourceId: Long, newStartEpochDay: Long, newEndEpochDay: Long): Long {
        val source = budgetDao.getById(sourceId) ?: error("Orçamento não encontrado.")
        val limits = budgetDao.getLimitsByBudget(sourceId)
        val newId = budgetDao.insertBudget(
            source.copy(
                id = 0,
                startEpochDay = newStartEpochDay,
                endEpochDay = newEndEpochDay,
                status = "ACTIVE",
                archivedAt = null,
            ),
        )
        if (limits.isNotEmpty()) {
            budgetDao.insertLimits(limits.map { it.copy(id = 0, budgetId = newId) })
        }
        return newId
    }

    override fun observeExecution(budgetId: Long): Flow<BudgetExecutionSummary> = flow {
        val budget = budgetDao.getById(budgetId) ?: return@flow
        val domainBudget = budget.toDomain()
        val limits = budgetDao.getLimitsByBudget(budgetId)
        val limitByCategory = limits.associate { it.categoryId to it.limitCents }

        // Direct expenses in period
        val directExpenses = ledgerEntryDao.getSettledExpensesInRange(domainBudget.startEpochDay, domainBudget.endEpochDay)
        val spentByCategory = mutableMapOf<Long, Long>()
        directExpenses.forEach { e ->
            val catId = e.categoryId ?: return@forEach
            spentByCategory[catId] = (spentByCategory[catId] ?: 0L) + e.amountCents.let { if (it < 0) -it else it }
        }

        // Card installments in period (by invoice due date)
        val cardSpends = cardDao.getActiveInstallmentSpendsInRange(domainBudget.startEpochDay, domainBudget.endEpochDay)
        cardSpends.forEach { row ->
            spentByCategory[row.categoryId] = (spentByCategory[row.categoryId] ?: 0L) + row.amountCents
        }

        // Category names
        val categoryNames = mutableMapOf<Long, String>()
        spentByCategory.keys.forEach { cid ->
            categoryNames[cid] = categoryDao.getById(cid)?.name ?: ""
        }
        limitByCategory.keys.forEach { cid ->
            if (cid !in categoryNames) {
                categoryNames[cid] = categoryDao.getById(cid)?.name ?: ""
            }
        }

        val allCategoryIds = (spentByCategory.keys + limitByCategory.keys).toSet()
        val categoryProgress = allCategoryIds.map { cid ->
            val spent = spentByCategory[cid] ?: 0L
            val limit = limitByCategory[cid]
            val remaining = if (limit != null) BudgetCalculator.remainingCents(limit, spent) else null
            val percent = if (limit != null) BudgetCalculator.consumedPercent(spent, limit) else 0.0
            val level = if (limit != null) BudgetCalculator.alertLevel(percent) else BudgetAlertLevel.NORMAL
            CategoryBudgetProgress(
                categoryId = cid,
                categoryName = categoryNames[cid] ?: "",
                limitCents = limit,
                spentCents = spent,
                remainingCents = remaining,
                consumedPercent = percent,
                alertLevel = level,
                hasLimit = limit != null,
            )
        }

        val totalSpent = spentByCategory.values.sum()
        val totalRemaining = BudgetCalculator.remainingCents(domainBudget.totalLimitCents, totalSpent)
        val totalPercent = BudgetCalculator.consumedPercent(totalSpent, domainBudget.totalLimitCents)
        val totalLevel = BudgetCalculator.alertLevel(totalPercent)

        emit(
            BudgetExecutionSummary(
                budgetId = budgetId,
                totalLimitCents = domainBudget.totalLimitCents,
                spentCents = totalSpent,
                remainingCents = totalRemaining,
                consumedPercent = totalPercent,
                alertLevel = totalLevel,
                categoryProgress = categoryProgress,
            ),
        )
    }

    override suspend fun getLimits(budgetId: Long): List<BudgetCategoryLimit> =
        budgetDao.getLimitsByBudget(budgetId).map { it.toDomain() }
}