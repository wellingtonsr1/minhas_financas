# Tasks: Módulo de Contas

**Input**: Design documents from `/specs/002-contas/`

**Prerequisites**: plan.md, spec.md

**Tests**: Incluídos. A Constituição X exige testes.

**Organization**: Tarefas por história de usuário, com bloqueios explícitos.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode rodar em paralelo (arquivos diferentes)
- **[Story]**: US1 a US7
- Caminhos exatos

## Decisões aprovadas

Todas as decisões aprovadas em 2026-12-25. A implementação depende de autorização
explícita do usuário.

---

## Phase 1: Setup

- [x] T001 Criar `feature/accounts/build.gradle.kts` e incluir `:feature:accounts` em `settings.gradle.kts`
- [x] T002 Ligar `implementation(project(":feature:accounts"))` no `app/build.gradle.kts`
- [x] T003 Criar textos pt-BR do módulo em `feature/accounts/src/main/res/values/strings.xml`
- [x] T004 Criar `feature/accounts/src/main/AndroidManifest.xml`
- [x] T004a Configurar o plugin Hilt e o KSP no `feature/accounts/build.gradle.kts`

---

## Phase 2: Foundational

- [x] T005 [P] Criar `core/domain/.../model/Account.kt`
- [x] T006 [P] Criar `core/domain/.../model/AccountType.kt` e `AccountStatus.kt`
- [x] T007 [P] Criar `core/domain/.../model/AccountBalance.kt`
- [x] T008 [P] Criar `core/domain/.../model/LedgerEntry.kt` e `LedgerEntryKind.kt`
- [x] T009 [P] Criar `core/domain/.../model/Transfer.kt`
- [x] T010 [P] Criar `core/domain/.../repository/AccountRepository.kt`
- [x] T011 [P] Criar `core/domain/.../repository/LedgerRepository.kt`
- [x] T012 [P] Criar `core/domain/.../repository/TransferRepository.kt`
- [x] T013 Criar `core/data/.../db/AccountEntity.kt` e `AccountDao.kt` com índices
- [x] T014 Criar `core/data/.../db/TransferEntity.kt` e `TransferDao.kt` com índice único em `request_id`
- [x] T015 Criar `core/data/.../db/LedgerEntryEntity.kt` e `LedgerEntryDao.kt` com índices
- [x] T016 Atualizar `AppDatabase.kt` para versão 2, entidades e esquema exportado
- [x] T017 Criar `core/data/.../db/Migrations.kt` com a migração 1 → 2
- [x] T018 Criar teste de migração em `core/data/src/androidTest/.../db/Migration1To2Test.kt`
- [x] T019 Implementar `core/data/.../repository/AccountRepositoryImpl.kt`
- [x] T020 Implementar `core/data/.../repository/LedgerRepositoryImpl.kt`
- [x] T021 Implementar `core/data/.../repository/TransferRepositoryImpl.kt` com transação única
- [x] T021a Criar `core/data/.../di/AccountsModule.kt` com as ligações Hilt dos três repositórios
- [x] T022 Criar casos de uso de conta em `core/domain/.../usecase/` (criar, editar, arquivar, reativar)
- [x] T023 Criar `CreateTransfer.kt` com validações e idempotência
- [x] T024 Criar `CalculateBalance.kt`
- [x] T025 Criar testes de banco em `core/data/src/androidTest/.../db/` (contas, lançamentos, transferência)

**Checkpoint**: domínio, banco v2 e repositórios prontos.

---

## Phase 3: US1 — Cadastrar conta (P1) 🎯 MVP

### Testes

- [x] T026 [P] [US1] Teste de validação do formulário em `feature/accounts/src/test/.../form/AccountFormValidationTest.kt`, incluindo data futura bloqueada e aviso de nome duplicado
- [x] T027 [P] [US1] Teste de gravação de conta em `feature/accounts/src/androidTest/.../form/AccountFormTest.kt`, com 100 contas, descarte ao cancelar e tempo de cadastro abaixo de 30 s

### Implementação

- [x] T028 [US1] Criar `AccountFormViewModel.kt` com estado e validação
- [x] T029 [US1] Criar `AccountFormScreen.kt` com os campos obrigatórios, estados de tela e aviso de nome duplicado
- [x] T030 [US1] Criar seletores de cor e ícone em `form/AccountAppearancePicker.kt`
- [x] T031 [US1] Criar rotas `accounts`, `accounts/new`, `accounts/{id}` e `accounts/{id}/history` em `app/.../navigation/`, e ligar o destino Contas à lista do módulo

---

## Phase 4: US2 — Consultar contas e saldos (P1)

### Testes

- [x] T032 [P] [US2] Teste da lista em `feature/accounts/src/androidTest/.../list/AccountsListTest.kt`
- [x] T033 [P] [US2] Teste do detalhe e composição do saldo em `feature/accounts/src/androidTest/.../detail/AccountDetailTest.kt`

### Implementação

- [x] T034 [US2] Criar `AccountsListViewModel.kt`
- [x] T035 [US2] Criar `AccountsListScreen.kt` com cards do Design System e estados de carregamento, vazio e erro
- [x] T036 [US2] Criar resumo do total em `list/AccountsTotalCard.kt`
- [x] T037 [US2] Criar `AccountDetailViewModel.kt`
- [x] T038 [US2] Criar `AccountDetailScreen.kt` com estados de carregamento, erro e sucesso
- [x] T039 [US2] Criar composição do saldo em `detail/BalanceBreakdown.kt`

---

## Phase 5: US3 — Editar conta (P2)

- [x] T040 [P] [US3] Teste de edição em `feature/accounts/src/androidTest/.../form/AccountEditTest.kt`
- [x] T041 [US3] Reutilizar `AccountFormScreen.kt` no modo edição
- [x] T042 [US3] Ligar `UpdateAccount` ao ViewModel e à navegação

---

## Phase 6: US4 — Arquivar e reativar (P2)

- [x] T043 [P] [US4] Teste de arquivamento e reativação em `feature/accounts/src/androidTest/.../detail/ArchiveAccountTest.kt`, com conta de saldo diferente de zero
- [x] T044 [US4] Criar diálogo de confirmação de arquivamento
- [x] T045 [US4] Ligar `ArchiveAccount` e `ReactivateAccount` ao detalhe
- [x] T046 [US4] Bloquear edição e transferência em conta arquivada

---

## Phase 7: US5 — Pesquisar, filtrar e ordenar (P3)

- [x] T047 [P] [US5] Teste de pesquisa, filtro e ordenação em `feature/accounts/src/androidTest/.../list/AccountsFilterTest.kt`
- [x] T048 [US5] Implementar pesquisa por nome e instituição
- [x] T049 [US5] Implementar filtros de status e tipo
- [x] T050 [US5] Implementar ordenação por nome, saldo e data

---

## Phase 8: US6 — Transferir entre contas (P2)

### Testes

- [x] T051 [P] [US6] Teste de transferência válida em `feature/accounts/src/androidTest/.../transfer/TransferTest.kt`
- [x] T052 [P] [US6] Teste de duplicidade e idempotência em `core/data/src/androidTest/.../db/TransferIdempotencyTest.kt`
- [x] T053 [P] [US6] Teste de falha atômica em `core/data/src/androidTest/.../db/TransferAtomicityTest.kt`

### Implementação

- [x] T054 [US6] Criar `TransferViewModel.kt`
- [x] T055 [US6] Criar `TransferScreen.kt`
- [x] T056 [US6] Adicionar ação Transferir no detalhe da conta
- [x] T057 [US6] Criar rota `accounts/{id}/transfer` em `app/.../navigation/`

---

## Phase 9: US7 — Histórico da conta (P3)

- [x] T058 [P] [US7] Teste do histórico em `feature/accounts/src/androidTest/.../history/AccountHistoryTest.kt`
- [x] T059 [US7] Criar `AccountHistoryViewModel.kt`
- [x] T060 [US7] Criar `AccountHistoryScreen.kt` com estados de carregamento, vazio e erro
- [x] T061 [US7] Criar diálogo de detalhe do lançamento
- [x] T062 [US7] Ligar filtros de período e tipo

---

## Phase 10: Polish

- [x] T063 [P] Testes de acessibilidade em `feature/accounts/src/androidTest/.../accessibility/AccountsAccessibilityTest.kt`
- [x] T064 [P] Testes de responsividade e tema em `feature/accounts/src/androidTest/.../ui/AccountsResponsiveTest.kt`
- [x] T065 Passar `./gradlew lintDebug` sem erro
- [x] T065a Criar teste de desempenho: 1.000 contas na lista e 100.000 lançamentos no saldo
- [x] T065b Testar modo avião e logs sem dados de conta
- [x] T066 Atualizar `docs/validacao.md` com os resultados
- [x] T067 Rodar a validação do `plan.md` e registrar

---

## Dependencies & Execution Order

- Setup (Phase 1) depende de autorização do usuário.
- Foundational (Phase 2) bloqueia todas as histórias.
- US1 e US2 formam o MVP.
- US3, US4 e US6 dependem de US1 e US2.
- US5 e US7 dependem de US2.
- Polish depende de todas as histórias.

### Parallel Opportunities

- T005 a T012.
- T026, T027, T032, T033, T040, T043, T047, T051, T052, T053, T058.
- T063, T064, T065a, T065b.

---

## Implementation Strategy

1. Obter autorização para implementar.
2. Setup e Foundational.
3. US1 e US2 (MVP).
4. US3, US4 e US6.
5. US5 e US7.
6. Polish e validação.

---

## Notes

- Não criar tabela duplicada de movimentações.
- Não permitir exclusão definitiva de conta.
- Não implementar receitas, despesas ou categorias.
- Não commitar sem autorização.
