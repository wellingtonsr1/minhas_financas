# Implementation Plan: Módulo de Contas

**Branch**: `002-contas` | **Date**: 2026-12-25 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/002-contas/spec.md`

## Summary

Criar o módulo de contas sobre a fundação da SPEC 001: cadastro ilimitado, tipos, edição,
arquivamento, reativação, pesquisa, filtros, ordenação, saldos calculados, transferências
entre contas e histórico por conta.

Inclui o módulo `feature:accounts`, o Room versão 2 com as tabelas `accounts`,
`transfers` e `ledger_entries`, a migração 1 para 2 e testes de integridade.

## Technical Context

**Language/Version**: Kotlin 2.1.0, JDK 17.

**Primary Dependencies**: as da SPEC 001 (Compose, Material 3, Navigation Compose, Room,
Hilt, Coroutines/Flow). Nenhuma dependência nova.

**Storage**: Room versão 2. Novas tabelas: `accounts`, `transfers`, `ledger_entries`.
Esquema exportado em `core/data/schemas`.

**Testing**: JUnit 4, coroutines-test, Room testing e MigrationTestHelper, Compose UI
Test, AndroidX Test.

**Target Platform**: Android, minSdk 26, targetSdk 36.

**Project Type**: mobile-app Android, modular.

**Performance Goals**: lista com 1.000 contas em até 1 s; saldo com 100.000 lançamentos
em até 200 ms.

**Constraints**: offline, sem permissão de rede, valores em centavos, migração sem perda,
Design System obrigatório, sem nova dependência.

**Scale/Scope**: 5 telas mais diálogos, 3 tabelas, 4 tipos de lançamento, 7 histórias de
usuário.

## Constitution Check

*GATE: Must pass before Phase 0. Re-check after Phase 1.*

| Princípio | Situação | Evidência |
|---|---|---|
| I — Governança | PASS | Escopo da SPEC 002; nada removido; D-006 a D-009 e D-012 aprovadas |
| II — Arquitetura | PASS | Módulos existentes + `feature:accounts`; sem dependência nova |
| III — Segurança | PASS | Sem rede; sem valores em logs; backup fica na SPEC 015 |
| IV — Integridade dos dados | PASS | Saldo calculado, transferência atômica, migração testada |
| V — Offline | PASS | Dados locais, sem internet |
| VI — UX/UI | PASS | Design System, temas, responsividade, animações discretas |
| VII — Acessibilidade | PASS | Rótulos, 48 dp, contraste, fonte ampliada |
| VIII — Desempenho | PASS | Índices e metas de consulta; banco fora da thread principal |
| IX — Backup | N/A | Fora desta SPEC |
| X — Testes | PASS | Unitários, banco, migração, interface e acessibilidade |
| XI — Documentação | PASS | spec, plan, tasks e checklist |
| XII — Evolução | PASS | Tipos por código estável; lançamentos reutilizados pela SPEC 004 |
| XIII — Design System | PASS | Somente tokens e componentes da SPEC 001 |

Sem violações. Todas as decisões aprovadas. A implementação depende de autorização do
usuário.

## Project Structure

### Documentation (this feature)

```text
specs/002-contas/
├── spec.md
├── plan.md
├── tasks.md
└── checklists/
    └── requirements.md
```

### Source Code (repository root)

```text
core/
├── domain/src/main/kotlin/br/com/minhasfinancas/domain/
│   ├── model/
│   │   ├── Account.kt
│   │   ├── AccountType.kt
│   │   ├── AccountStatus.kt
│   │   ├── AccountBalance.kt
│   │   ├── LedgerEntry.kt
│   │   ├── LedgerEntryKind.kt
│   │   └── Transfer.kt
│   ├── repository/
│   │   ├── AccountRepository.kt
│   │   ├── LedgerRepository.kt
│   │   └── TransferRepository.kt
│   └── usecase/
│       ├── CreateAccount.kt
│       ├── UpdateAccount.kt
│       ├── ArchiveAccount.kt
│       ├── ReactivateAccount.kt
│       ├── CreateTransfer.kt
│       └── CalculateBalance.kt
├── data/src/main/kotlin/br/com/minhasfinancas/data/
│   ├── db/
│   │   ├── AccountEntity.kt
│   │   ├── AccountDao.kt
│   │   ├── TransferEntity.kt
│   │   ├── TransferDao.kt
│   │   ├── LedgerEntryEntity.kt
│   │   ├── LedgerEntryDao.kt
│   │   └── Migrations.kt
│   ├── repository/
│   │   ├── AccountRepositoryImpl.kt
│   │   ├── TransferRepositoryImpl.kt
│   │   └── LedgerRepositoryImpl.kt
│   └── di/
│       └── AccountsModule.kt
└── ui/ (sem alteração de componentes; reutiliza os da SPEC 001)
feature/
└── accounts/
    ├── build.gradle.kts
    └── src/main/kotlin/br/com/minhasfinancas/accounts/
        ├── list/AccountsListScreen.kt
        ├── list/AccountsListViewModel.kt
        ├── detail/AccountDetailScreen.kt
        ├── detail/AccountDetailViewModel.kt
        ├── form/AccountFormScreen.kt
        ├── form/AccountFormViewModel.kt
        ├── transfer/TransferScreen.kt
        ├── transfer/TransferViewModel.kt
        ├── history/AccountHistoryScreen.kt
        └── history/AccountHistoryViewModel.kt
app/
└── navigation/ (rotas do módulo de contas)
```

**Structure Decision**: manter os módulos da SPEC 001 e criar `feature:accounts` para as
telas. `core:data` recebe as entidades e repositórios. `core:domain` recebe modelos,
regras de saldo e casos de uso. `app` apenas liga as rotas ao novo módulo.

## Phase 0: Research

| ID | Questão | Decisão proposta | Justificativa |
|---|---|---|---|
| D-006 | Saldo atual | Calculado: saldo inicial + soma dos lançamentos (aprovada) | Evita coluna duplicada e inconsistência (RN-002) |
| D-007 | Saldo negativo | Permitido, com destaque (aprovada) | O Documento Mestre não proíbe; contas podem ficar negativas |
| D-008 | Arquivar com pendências | Permitir com qualquer saldo nesta SPEC; bloquear com pendência na SPEC 004 (aprovada) | Preserva histórico e evita operação em conta inativa |
| D-009 | Modelo da transferência | 1 `Transfer` + 2 `LedgerEntry` (aprovada) | Histórico único e consultável pelas duas contas |
| D-010 | Nome duplicado | Avisar e permitir (aprovada) | Contas com mesma instituição podem repetir nome |
| D-011 | Data futura | Bloquear (aprovada) | Saldo inicial é um ponto de partida ocorrido |
| D-012 | Escopo das transferências | Criar e consultar aqui; editar e estornar na SPEC 004 (aprovada) | Alinhado ao Documento Mestre |
| R-201 | Tipos de conta | Código em texto + enum no domínio | Permite novos tipos sem migração destrutiva |
| R-202 | Dinheiro | `Long` em centavos | Constituição IV: sem ponto flutuante |
| R-203 | Datas | `LocalDate` no domínio; epoch day no banco | minSdk 26 tem `java.time` |

## Phase 1: Design

### Data Model

**accounts**

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | INTEGER | PK, autoincremento |
| `name` | TEXT | NOT NULL, 1 a 80 caracteres |
| `type` | TEXT | NOT NULL, código estável |
| `institution` | TEXT | opcional, até 80 |
| `initial_balance_cents` | INTEGER | NOT NULL |
| `initial_balance_epoch_day` | INTEGER | NOT NULL |
| `color_argb` | INTEGER | NOT NULL |
| `icon_key` | TEXT | NOT NULL |
| `description` | TEXT | opcional, até 500 |
| `status` | TEXT | NOT NULL: `ACTIVE` ou `ARCHIVED` |
| `created_at` | INTEGER | NOT NULL |
| `archived_at` | INTEGER | opcional |

Índices: `index_accounts_status`, `index_accounts_name`.

**transfers**

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | INTEGER | PK, autoincremento |
| `request_id` | TEXT | NOT NULL, único (idempotência) |
| `from_account_id` | INTEGER | FK accounts, NOT NULL |
| `to_account_id` | INTEGER | FK accounts, NOT NULL |
| `amount_cents` | INTEGER | NOT NULL, maior que zero |
| `occurred_on_epoch_day` | INTEGER | NOT NULL |
| `description` | TEXT | opcional, até 500 |
| `created_at` | INTEGER | NOT NULL |

Índices: único em `request_id`, `index_transfers_from`, `index_transfers_to`,
`index_transfers_date`. A regra origem diferente de destino é validada no domínio.

**ledger_entries**

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | INTEGER | PK, autoincremento |
| `account_id` | INTEGER | FK accounts, NOT NULL |
| `kind` | TEXT | NOT NULL: `INCOME`, `EXPENSE`, `TRANSFER_IN`, `TRANSFER_OUT` |
| `amount_cents` | INTEGER | NOT NULL, com sinal |
| `occurred_on_epoch_day` | INTEGER | NOT NULL |
| `description` | TEXT | opcional |
| `transfer_id` | INTEGER | FK transfers, opcional |
| `created_at` | INTEGER | NOT NULL |

Índices: `index_ledger_account_date` em `(account_id, occurred_on_epoch_day)`,
`index_ledger_transfer` em `transfer_id`, único em `(transfer_id, account_id)`.

**Migração 1 → 2**

- Criar as três tabelas e os índices.
- Preservar `app_metadata`.
- Sem `fallbackToDestructiveMigration`.
- Teste com `MigrationTestHelper` e o esquema exportado da versão 2.

### Interfaces

- `AccountRepository`: listar, observar, buscar por id, criar, atualizar, arquivar,
  reativar.
- `LedgerRepository`: lançamentos por conta, filtros por período e tipo, saldo.
- `TransferRepository`: criar transferência com dois lançamentos na mesma transação.
- `CreateTransfer`: valida contas ativas, origem diferente de destino, valor maior que
  zero e idempotência.

### Validation

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew :core:data:connectedDebugAndroidTest
./gradlew :feature:accounts:connectedDebugAndroidTest
./gradlew lintDebug
```

Critérios de saída: build sem erro, saldos iguais à soma, migração 1 → 2 passa, Lint sem
erro, telas conforme Design System.

## Constitution Check (pós-design)

O design mantém saldo calculado, transferência atômica, migração explícita e Design
System. Continua PASS. Todas as decisões estão aprovadas.

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|---|---|---|
| Novo módulo `feature:accounts` | Isolar telas de contas | Colocar no `app` mistura telas e navegação |
| Tabela `ledger_entries` | Fonte única para saldo e histórico | Tabela por tipo cria duplicidade de saldo |
| `request_id` na transferência | Evitar duplicidade | Sem id, toque duplo pode criar duas operações |
