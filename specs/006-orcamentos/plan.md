# Plano Técnico — SPEC 006: Orçamentos e Planejamento Financeiro

**Data:** 2026-12-25  
**Base:** `specs/006-orcamentos/spec.md`  
**Versão atual do Room:** 5 → **Nova versão:** 6  

---

## 1. Arquitetura Modular

- **`:core:domain`:** Modelos `Budget`, `BudgetPeriodType`, `BudgetStatus`, `BudgetCategoryLimit`, `BudgetExecutionSummary`, `CategoryBudgetProgress`; `BudgetRepository`; `BudgetCalculator` (cálculo puro de consumo, restante, percentual e faixa de alerta); casos de uso (`CreateBudget`, `UpdateBudget`, `ArchiveBudget`, `DuplicateBudget`, `GetBudgetExecution`).
- **`:core:data`:** Entidades `BudgetEntity`, `BudgetCategoryLimitEntity`; `BudgetDao`; `BudgetRepositoryImpl`; `BudgetsModule`; `MIGRATION_5_6` em `Migrations.kt` e `AppDatabase` v6.
- **`:feature:budgets`:** Novo módulo Compose/MVVM usando `:core:ui` (`BudgetsListScreen` substituindo o placeholder `PlanejamentoScreen`, `BudgetFormScreen`, `BudgetDetailScreen`, `BudgetComparisonScreen`).
- **`:app`:** Registrar rotas em `AppNavHost.kt` e incluir `:feature:budgets` em `settings.gradle.kts` e `app/build.gradle.kts`.

---

## 2. Modelo de Dados Proposto (Room v6)

- **`budgets`**: `id`, `name`, `periodType` (`MONTHLY`, `WEEKLY`, `CUSTOM`), `startEpochDay`, `endEpochDay`, `totalLimitCents`, `notes`, `status` (`ACTIVE`, `ARCHIVED`), `createdAt`, `archivedAt`.
- **`budget_category_limits`**: `id`, `budgetId` (FK `budgets.id` `CASCADE`), `categoryId` (FK `categories.id` `RESTRICT`), `limitCents`, índice único `(budgetId, categoryId)`.

---

## 3. Estratégia de Migração Room (`MIGRATION_5_6`)

- Cria `budgets` e `budget_category_limits` com seus índices e FKs, preservando integralmente todos os dados das SPECs 001–005. Validada por `Migration5To6Test`.

---

## 4. Estratégia de Testes

- **Domínio:** `BudgetCalculatorTest` (consumo, restante, percentual, faixas de alerta 50%/75%/90%/100%, despesas canceladas excluídas, `CARD_PAYMENT` excluído).
- **Dados:** `Migration5To6Test` e `BudgetDaoTest` (queries de soma por período e categoria).
- **UI/Acessibilidade:** Fluxos de criação, edição, duplicação, TalkBack, `WindowWidthSizeClass` e temas Claro/Escuro.
