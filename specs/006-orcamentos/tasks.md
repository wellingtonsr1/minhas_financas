# Tasks: SPEC 006 — Orçamentos e Planejamento Financeiro

**Input**: Design documents from `/specs/006-orcamentos/`  
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/

**Tests**: Incluídos (Constituição X exige testes proporcionais à criticidade).

**Organization**: Tarefas agrupadas por história de usuário (US1–US5) para implementação e teste independentes.

## Path Conventions
- `:core:domain` → `core/domain/src/main/kotlin/br/com/minhasfinancas/domain/`
- `:core:data` → `core/data/src/main/kotlin/br/com/minhasfinancas/data/`
- `:feature:budgets` → `feature/budgets/src/main/kotlin/br/com/minhasfinancas/budgets/`
- `:app` → `app/src/main/kotlin/br/com/minhasfinancas/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Inicialização do módulo e estrutura base.

- [x] T001 Criar módulo `:feature:budgets` com `build.gradle.kts` em `feature/budgets/build.gradle.kts`
- [x] T002 [P] Registrar `include(":feature:budgets")` em `settings.gradle.kts`
- [x] T003 [P] Adicionar `implementation(project(":feature:budgets"))` em `app/build.gradle.kts`
- [x] T004 [P] Criar estrutura de pacotes base em `feature/budgets/src/main/kotlin/br/com/minhasfinancas/budgets/`

**Checkpoint**: Módulo compilável.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Modelos, migração e repositório base que bloqueiam todas as histórias.

- [x] T005 [P] Criar enum `BudgetPeriodType` (MONTHLY, WEEKLY, CUSTOM) em `core/domain/.../model/BudgetPeriodType.kt`
- [x] T006 [P] Criar enum `BudgetStatus` (ACTIVE, ARCHIVED) em `core/domain/.../model/BudgetStatus.kt`
- [x] T007 [P] Criar enum `BudgetAlertLevel` em `core/domain/.../model/BudgetAlertLevel.kt`
- [x] T008 Criar data class `Budget` em `core/domain/.../model/Budget.kt`
- [x] T009 Criar data class `BudgetCategoryLimit` em `core/domain/.../model/BudgetCategoryLimit.kt`
- [x] T010 Criar `BudgetRepository` interface em `core/domain/.../repository/BudgetRepository.kt`
- [x] T011 Criar `BudgetCalculator` (consumo, restante, percentual, faixa de alerta) em `core/domain/.../usecase/BudgetCalculator.kt`
- [x] T012 [P] Criar `BudgetEntity` em `core/data/.../db/BudgetEntity.kt`
- [x] T013 [P] Criar `BudgetCategoryLimitEntity` em `core/data/.../db/BudgetCategoryLimitEntity.kt`
- [x] T014 Criar `MIGRATION_5_6` em `core/data/.../db/Migrations.kt` e atualizar `AppDatabase` para version 6
- [x] T015 Criar `BudgetDao` em `core/data/.../db/BudgetDao.kt` (queries de soma por período e categoria, excluindo CANCELLED e CARD_PAYMENT)
- [x] T016 Criar `BudgetRepositoryImpl` em `core/data/.../repository/BudgetRepositoryImpl.kt`
- [x] T017 Criar `BudgetsModule` (Hilt) em `core/data/.../di/BudgetsModule.kt`
- [x] T018 [P] Testes unitários `BudgetCalculatorTest` em `core/domain/src/test/.../BudgetCalculatorTest.kt`
- [x] T019 [P] Criar `Migration5To6Test` em `core/data/src/androidTest/.../Migration5To6Test.kt`
- [x] T020 [P] Criar `BudgetDaoTest` em `core/data/src/androidTest/.../BudgetDaoTest.kt`

**Checkpoint**: Fundação pronta — histórias podem iniciar.

---

## Phase 3: User Story 1 — Criar Orçamento (Priority: P1) 🎯 MVP

**Goal**: Permitir criar orçamento mensal/semanal/personalizado com nome, datas, valor total e limites por categoria.

**Independent Test**: Criar um orçamento de despesa e conferir na lista.

### Tests (se solicitados)
- [x] T021 [P] [US1] Teste unitário `CreateBudget` em `core/domain/src/test/.../CreateBudgetTest.kt`

### Implementation
- [x] T022 [P] [US1] Criar `CreateBudget` use case em `core/domain/.../usecase/CreateBudget.kt`
- [x] T023 [P] [US1] Criar `UpdateBudget` use case em `core/domain/.../usecase/UpdateBudget.kt`
- [x] T024 [P] [US1] Criar `ArchiveBudget` use case em `core/domain/.../usecase/ArchiveBudget.kt`
- [x] T025 [US1] Criar `BudgetsListScreen` substituindo `PlanejamentoScreen` em `feature/budgets/.../list/BudgetsListScreen.kt`
- [x] T026 [US1] Criar `BudgetsListViewModel` em `feature/budgets/.../list/BudgetsListViewModel.kt`
- [x] T027 [US1] Criar `BudgetFormScreen` em `feature/budgets/.../form/BudgetFormScreen.kt`
- [x] T028 [US1] Criar `BudgetFormViewModel` em `feature/budgets/.../form/BudgetFormViewModel.kt`
- [x] T029 [US1] Substituir `PlanejamentoScreen` em `AppNavHost.kt` pelas rotas de `:feature:budgets`
- [x] T030 [US1] Validar Design System, TalkBack e temas no `BudgetsListScreen`/`BudgetFormScreen`

**Checkpoint**: US1 funcional e testável independentemente.

---

## Phase 4: User Story 2 — Planejar por Categoria (Priority: P2)

**Goal**: Definir limites individuais por categoria/subcategoria e visualizar planejado, realizado, restante e percentual.

**Independent Test**: Definir limite em uma categoria e conferir progresso.

### Implementation
- [x] T031 [P] [US2] Criar `BudgetCategoryLimit` persistência e vínculo com `Category` (RESTRICT) em `BudgetCategoryLimitEntity`
- [x] T032 [US2] Implementar edição de limites por categoria em `BudgetFormScreen`/`BudgetFormViewModel`
- [x] T033 [US2] Exibir "Sem limite" para categorias com gastos mas sem limite em `BudgetDetailScreen`
- [x] T034 [US2] Validar que apenas `CategoryType.EXPENSE` pode ter limite (validação em `CreateBudget`/`UpdateBudget`)

**Checkpoint**: US2 funcional e testável independentemente.

---

## Phase 5: User Story 3 — Acompanhar Execução (Priority: P2)

**Goal**: Visualizar na aba Planejamento o total planejado, gasto, saldo, percentual e categorias próximas/acima do limite.

**Independent Test**: Registrar despesas e conferir indicadores.

### Implementation
- [x] T035 [P] [US3] Criar `GetBudgetExecution` use case em `core/domain/.../usecase/GetBudgetExecution.kt`
- [x] T036 [US3] Criar `BudgetDetailScreen` em `feature/budgets/.../detail/BudgetDetailScreen.kt`
- [x] T037 [US3] Criar `BudgetDetailViewModel` em `feature/budgets/.../detail/BudgetDetailViewModel.kt`
- [x] T038 [US3] Implementar indicadores (remainingCents, consumedPercent, alertLevel) na UI
- [x] T039 [US3] Implementar alertas visuais in-app (faixas 50/75/90/100%) em `BudgetDetailScreen`

**Checkpoint**: US3 funcional e testável independentemente.

---

## Phase 6: User Story 4 — Alertas Visuais e Configuráveis (Priority: P2)

**Goal**: Receber avisos visuais nas faixas padrão (50%, 75%, 90%, 100%, excedido).

**Independent Test**: Atingir cada faixa e conferir mudança visual.

### Implementation
- [x] T040 [US4] Implementar lógica de faixa de alerta em `BudgetCalculator` (já em T011, validar)
- [x] T041 [US4] Aplicar estilos visuais por faixa em `BudgetDetailScreen` e `BudgetsListScreen`
- [x] T042 [US4] Garantir acessibilidade (TalkBack descreve faixa) nos componentes de alerta

**Checkpoint**: US4 funcional e testável independentemente.

---

## Phase 7: User Story 5 — Histórico e Comparação (Priority: P3)

**Goal**: Consultar orçamentos encerrados, comparar períodos e duplicar/reaproveitar limites.

**Independent Test**: Arquivar, consultar histórico e duplicar orçamento.

### Implementation
- [x] T043 [P] [US5] Criar `DuplicateBudget` use case em `core/domain/.../usecase/DuplicateBudget.kt`
- [x] T044 [US5] Implementar duplicação (copiar nome, tipo e limites) em `BudgetFormScreen`/ViewModel
- [x] T045 [US5] Criar `BudgetComparisonScreen` em `feature/budgets/.../comparison/BudgetComparisonScreen.kt`
- [x] T046 [US5] Criar `BudgetComparisonViewModel` em `feature/budgets/.../comparison/BudgetComparisonViewModel.kt`
- [x] T047 [US5] Garantir exibição de categorias arquivadas em orçamentos históricos (RF-07)

**Checkpoint**: US5 funcional e testável independentemente.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Melhorias que afetam múltiplas histórias.

- [x] T048 [P] Validar Design System, TalkBack, responsividade e temas Claro/Escuro em todas as telas
- [x] T049 [P] Executar suíte completa de testes unitários e de migração
- [x] T050 [P] Atualizar `docs/validacao.md` com validação da SPEC 006
- [ ] T051 Executar `quickstart.md` (cenários de validação)
- [x] T052 Gerar APK e validar instalação

---

## Dependencies & Execution Order

### Phase Dependencies
- Setup (Phase 1) → Foundational (Phase 2) → User Stories (Phase 3+) → Polish (Phase N)
- User stories dependem da Foundational; podem rodar em paralelo após ela.

### User Story Dependencies
- US1 (P1): pode iniciar após Foundational.
- US2 (P2): pode iniciar após Foundational; integra com US1 mas testável independente.
- US3 (P2): pode iniciar após Foundational.
- US4 (P2): depende de US3 (alertas na UI de detalhe).
- US5 (P3): pode iniciar após Foundational.

### Within Each Story
- Modelos → serviços → UI → validação.

---

## Implementation Strategy

### MVP First (US1 Only)
1. Phase 1 + Phase 2.
2. Phase 3 (US1).
3. STOP e validar US1 independentemente.
4. Deploy/demo.

### Incremental Delivery
1. Setup + Foundational → base pronta.
2. US1 → teste → demo (MVP).
3. US2 + US3 → teste → demo.
4. US4 → teste → demo.
5. US5 → teste → demo.

---

## Notes
- [P] = arquivos diferentes, sem dependências.
- [USn] = mapeia tarefa à história de usuário.
- Verificar testes falham antes de implementar (TDD quando aplicável).
- Commit após cada tarefa ou grupo lógico.
