# Data Model — SPEC 006: Orçamentos e Planejamento Financeiro

**Base:** `specs/006-orcamentos/spec.md`, `specs/006-orcamentos/plan.md`

## Entidades

### Budget
| Campo | Tipo | Regras |
|-------|------|--------|
| id | Long (PK, auto) | — |
| name | String | Obrigatório, não vazio |
| periodType | BudgetPeriodType | MONTHLY, WEEKLY, CUSTOM |
| startEpochDay | Long | `startDate <= endDate` |
| endEpochDay | Long | `startDate <= endDate` |
| totalLimitCents | Long | > 0 |
| notes | String? | Opcional |
| status | BudgetStatus | ACTIVE, ARCHIVED |
| createdAt | Long | epoch millis |
| archivedAt | Long? | null se ativo |

### BudgetCategoryLimit
| Campo | Tipo | Regras |
|-------|------|--------|
| id | Long (PK, auto) | — |
| budgetId | Long (FK budgets.id, CASCADE) | — |
| categoryId | Long (FK categories.id, RESTRICT) | Apenas `CategoryType.EXPENSE` |
| limitCents | Long | > 0 |
| Índice único | (budgetId, categoryId) | — |

### BudgetPeriodType
Enum: `MONTHLY`, `WEEKLY`, `CUSTOM`.

### BudgetStatus
Enum: `ACTIVE`, `ARCHIVED`.

### BudgetAlertLevel
Enum: `NORMAL` (<50%), `ATTENTION_LIGHT` (50–74%), `ATTENTION` (75–89%), `CRITICAL` (90–99%), `EXCEEDED` (>=100%).

### BudgetExecutionSummary
- budgetId, totalLimitCents, spentCents, remainingCents, consumedPercent, alertLevel, per-category progress list.

### CategoryBudgetProgress
- categoryId, categoryName, limitCents, spentCents, remainingCents, consumedPercent, alertLevel, hasLimit (false = "Sem limite").

## Relacionamentos
- `Budget` 1:N `BudgetCategoryLimit` (cascade on delete).
- `BudgetCategoryLimit` N:1 `Category` (RESTRICT on delete; categoria arquivada permanece referenciável em histórico).

## Validações
- `startDate <= endDate`.
- `totalLimitCents > 0`.
- `limitCents > 0`.
- `categoryId` deve referenciar categoria de despesa (`CategoryType.EXPENSE`).
- Categorias sem limite podem ser exibidas como "Sem limite" na visão detalhada se tiverem gastos.

## State Transitions
- Budget: ACTIVE → ARCHIVED (arquivar); reativação não automática (consistente com categorias).
- Duplicação: copia nome, tipo e limites para novo período; status ACTIVE.

## Histórico
- Categorias arquivadas posteriormente continuam exibidas em orçamentos históricos sem perda de dados (RF-07).