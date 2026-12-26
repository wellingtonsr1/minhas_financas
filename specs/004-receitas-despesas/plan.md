# Plano Técnico — SPEC 004: Receitas e Despesas

**Data:** 2026-12-25  
**Base:** `specs/004-receitas-despesas/spec.md`  
**Versão atual do Room:** 3 → **Nova versão:** 4  

---

## 1. Arquitetura e Organização Modular

Seguindo a arquitetura MVVM + Clean Architecture modular existente:
- **`:core:domain`**:
  - Atualizar `LedgerEntry` e `LedgerEntryKind` (se necessário) e adicionar `TransactionStatus` (`SETTLED`, `PENDING`, `CANCELLED`).
  - Criar `TransactionRepository` (ou expandir `AccountRepository` mantendo coesão — recomendado `TransactionRepository` dedicado para receitas/despesas e atualização em `TransferRepository`/métodos de transferência).
  - Casos de uso: `CreateTransaction`, `UpdateTransaction`, `CancelTransaction`, `GetTransactionsFiltered`, `GetTransactionDetail`, `UpdateTransfer`, `CancelTransfer`.
- **`:core:data`**:
  - Atualizar `LedgerEntryEntity` e `TransferEntity` para suportar `categoryId`, `settledOnEpochDay`, `notes`, `status` e `updatedAt`/`cancelledAt`.
  - Criar `MIGRATION_3_4` em `Migrations.kt` e atualizar `AppDatabase` para `version = 4`.
  - Atualizar `AccountDao` para filtrar `status = 'SETTLED'` no cálculo de `balanceCents`.
  - Criar `TransactionDao` (ou expandir `LedgerEntryDao`) com queries filtradas reativas (`Flow`).
  - Implementar `TransactionRepositoryImpl` e binding Hilt em `TransactionsModule`.
- **`:feature:transactions`** (novo módulo de feature, seguindo o padrão de `:feature:accounts` e `:feature:categories`):
  - `TransactionsListScreen` (substituindo o placeholder `MovimentacoesScreen` na aba `Movimentacoes`).
  - `TransactionFormScreen` (cadastro e edição de receita/despesa).
  - `TransactionDetailScreen` (detalhes em modo leitura + ações).
  - `TransferDetailScreen` / `TransferFormScreen` (edição/cancelamento/estorno de transferências).
- **`:app`**:
  - Registrar rotas em `AppNavHost.kt` e incluir `:feature:transactions` em `settings.gradle.kts` e `app/build.gradle.kts`.

---

## 2. Modelo de Dados Proposto

### 2.1. Alterações em `ledger_entries`
- `categoryId: Long?` (FK para `categories(id)` com `onDelete = ForeignKey.RESTRICT`; obrigatório para `INCOME`/`EXPENSE`, `NULL` para `TRANSFER_IN`/`TRANSFER_OUT`).
- `settledOnEpochDay: Long?` (data de pagamento/recebimento efetivo, quando diferente de `occurredOnEpochDay`).
- `notes: String?` (observações opcionais).
- `status: String NOT NULL DEFAULT 'SETTLED'` (`SETTLED`, `PENDING`, `CANCELLED`).
- `updatedAt: Long?`
- `cancelledAt: Long?`
- Novos índices: `index_ledger_category_id`, `index_ledger_status`, `index_ledger_date`.

### 2.2. Alterações em `transfers`
- `status: String NOT NULL DEFAULT 'SETTLED'` (`SETTLED`, `CANCELLED`).
- `notes: String?`
- `updatedAt: Long?`
- `cancelledAt: Long?`

---

## 3. Estratégia de Migração Room (`MIGRATION_3_4`)

- Como o SQLite/Room permite `ALTER TABLE ... ADD COLUMN`, a `MIGRATION_3_4` adicionará as novas colunas com valores padrão seguros (`status TEXT NOT NULL DEFAULT 'SETTLED'`, demais colunas `NULL`), preservando 100% dos registros das SPECs 001, 002 e 003.
- Os novos índices serão criados com `CREATE INDEX IF NOT EXISTS ...`.
- Para a FK de `categoryId` em `ledger_entries`, caso o SQLite não suporte `ADD CONSTRAINT FOREIGN KEY` via `ALTER TABLE`, a `MIGRATION_3_4` recriará a tabela `ledger_entries_new` com a FK, copiará os dados existentes e renomeará (`DROP TABLE ledger_entries; ALTER TABLE ledger_entries_new RENAME TO ledger_entries;`).
- **Teste obrigatório:** `Migration3To4Test` validando que contas, saldos e transferências da v3 permanecem íntegros na v4.

---

## 4. Integração Transacional e Consistência

- **Criação:** `@Transaction` insere em `ledger_entries`.
- **Edição:** `@Transaction` valida que `status != CANCELLED`, atualiza o registro existente em `ledger_entries` (sem criar duplicata). Como o saldo da conta é calculado dinamicamente via `SUM(amountCents)` em `AccountDao`, a alteração de `accountId`, `amountCents` ou `kind` reflete imediatamente nos saldos das contas envolvidas.
- **Cancelamento:** `@Transaction` atualiza `status = 'CANCELLED'` e `cancelledAt = now`. O `AccountDao` passa a ignorar `status != 'SETTLED'`, revertendo o saldo automaticamente.
- **Transferência (Edição/Cancelamento):** `@Transaction` atualiza `transfers` e os dois registros em `ledger_entries` vinculados pelo `transferId` simultaneamente.

---

## 5. Estratégia de Testes

1. **Unitários (`:core:domain`):** Validação de valores (> 0), incompatibilidade de categoria (`INCOME` vs `EXPENSE`), bloqueio de edição em registro cancelado, transferência para mesma conta.
2. **Banco e Migração (`:core:data`):** `Migration3To4Test`, `TransactionDaoTest` (filtros combinados, cálculo de saldo ignorando `CANCELLED` e `PENDING`, atomicidade).
3. **ViewModel e UI (`:feature:transactions`):** Testes de estado da listagem, formulário, confirmação de exclusão/edição com impacto financeiro, acessibilidade (TalkBack) e temas claro/escuro.

---

## 6. Riscos Técnicos e Impactos

- **Impacto na SPEC 002:** `AccountDao` atualmente soma todos os `ledger_entries` sem filtrar `status`. Ao adicionar `WHERE status = 'SETTLED'`, todas as queries de saldo devem ser atualizadas de forma consistente.
- **Migração com FK:** Recriar `ledger_entries` na `MIGRATION_3_4` exige atenção à ordem das FKs (`accounts`, `transfers`, `categories`) e `PRAGMA foreign_keys` no teste de migração.
