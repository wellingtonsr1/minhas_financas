# Contrato — BudgetRepository

**Módulo:** `:core:domain` / `:core:data`

## Operações

- `observeAll(status: BudgetStatus?): Flow<List<Budget>>`
- `observeById(id: Long): Flow<Budget?>`
- `create(budget: Budget, limits: List<BudgetCategoryLimit>): Long` — em `@Transaction`
- `update(budget: Budget, limits: List<BudgetCategoryLimit>): Unit` — em `@Transaction`
- `archive(id: Long, archivedAt: Long): Unit`
- `duplicate(sourceId: Long, newStart: Long, newEnd: Long): Long` — copia nome, tipo e limites
- `getExecution(budgetId: Long): Flow<BudgetExecutionSummary>`

## Regras de consulta (BudgetDao)
- Soma de despesas no período `[startEpochDay, endEpochDay]`: `kind = EXPENSE`, `status = SETTLED`, `date` no intervalo; excluir `CANCELLED`.
- Cartão: por data da compra (`card_purchases`) ou data de vencimento da parcela (`card_installments`); nunca somar `CARD_PAYMENT`.
- Despesas `CANCELLED` excluídas; edições refletem automaticamente.

## Garantias
- Operações de criação/edição/duplicação em `@Transaction` (RNF-02).
- Valores em `Long` centavos (RNF-01).