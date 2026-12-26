# Tarefas — SPEC 004: Receitas e Despesas

**Total planejado:** 18 tarefas em 5 fases  
**Pré-requisito:** Aprovação da `spec.md` e `plan.md` pelo proprietário.

---

## Fase 1 — Domínio (`:core:domain`)
- [ ] **T01:** Criar `TransactionStatus` (`SETTLED`, `PENDING`, `CANCELLED`) e atualizar `LedgerEntry` / `Transfer` com `categoryId`, `settledOnEpochDay`, `notes`, `status`, `updatedAt`, `cancelledAt`.
- [ ] **T02:** Definir interface `TransactionRepository` (cadastro, edição, cancelamento, consulta filtrada, detalhes) e métodos de edição/cancelamento de transferências.
- [ ] **T03:** Implementar casos de uso: `CreateTransaction`, `UpdateTransaction`, `CancelTransaction`, `GetTransactionsFiltered`, `GetTransactionDetail`.
- [ ] **T04:** Implementar casos de uso de transferência: `UpdateTransfer` e `CancelTransfer`.
- [ ] **T05:** Criar testes unitários de domínio (validações de valor, compatibilidade de categoria, bloqueio de edição em cancelados, transferência mesma conta).

## Fase 2 — Dados e Migração (`:core:data`)
- [ ] **T06:** Atualizar `LedgerEntryEntity` (com FK para `CategoryEntity`) e `TransferEntity`.
- [ ] **T07:** Implementar `MIGRATION_3_4` em `Migrations.kt`, atualizar `AppDatabase` para `version = 4` e gerar schema `4.json`.
- [ ] **T08:** Atualizar `AccountDao` para filtrar `status = 'SETTLED'` no cálculo de `balanceCents`.
- [ ] **T09:** Criar `TransactionDao` com queries reativas filtradas e transações atômicas; implementar `TransactionRepositoryImpl` e `TransactionsModule` (Hilt).
- [ ] **T10:** Criar `Migration3To4Test` e `TransactionDaoTest` (cálculo de saldo, filtros, edição e cancelamento transacional).

## Fase 3 — Interface e ViewModels (`:feature:transactions`)
- [ ] **T11:** Criar módulo `:feature:transactions` (`build.gradle.kts`, registro em `settings.gradle.kts` e `:app`).
- [ ] **T12:** Implementar `TransactionsListViewModel` e `TransactionsListScreen` (agrupamento por dia, resumo do período, filtros combináveis, busca e estado vazio).
- [ ] **T13:** Implementar `TransactionFormViewModel` e `TransactionFormScreen` (cadastro e edição de receita/despesa, seleção de conta/categoria ativa, confirmação de impacto financeiro).
- [ ] **T14:** Implementar `TransactionDetailViewModel` e `TransactionDetailScreen` (modo leitura, ações de editar e cancelar com confirmação).
- [ ] **T15:** Implementar detalhes, edição e cancelamento/estorno de transferências internas integrados ao fluxo de movimentações.

## Fase 4 — Navegação e Integração (`:app`)
- [ ] **T16:** Substituir placeholder `MovimentacoesScreen` em `AppNavHost.kt` pelas rotas de `:feature:transactions` e conectar FAB/atalhos de novo lançamento.

## Fase 5 — Validação, Acessibilidade e Documentação
- [ ] **T17:** Validar acessibilidade (TalkBack), responsividade (`Compact`/`Medium`/`Expanded`) e temas Claro/Escuro conforme `docs/design-system.md`.
- [ ] **T18:** Executar suíte completa de testes (`testDebugUnitTest` e testes de migração/DAO) e atualizar `docs/validacao.md`.
