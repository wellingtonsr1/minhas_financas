# Plano Técnico — SPEC 005: Cartões de Crédito

**Data:** 2026-12-25  
**Base:** `specs/005-cartoes/spec.md`  
**Versão atual do Room:** 4 → **Nova versão:** 5  

---

## 1. Arquitetura Modular

- **`:core:domain`:** Modelos `CreditCard`, `CardPurchase`, `CardInstallment`, `CardInvoice`, `CardPayment`; `CardRepository`; casos de uso (`CreateCard`, `RegisterCardPurchase`, `PayCardInvoice`, `CancelCardPurchase`, `GetCardInvoices`, `GetCardLimitSummary`).
- **`:core:data`:** Entidades `CreditCardEntity`, `CardPurchaseEntity`, `CardInstallmentEntity`, `CardInvoiceEntity`, `CardPaymentEntity`; `CardDao`; `CardRepositoryImpl`; `CardsModule`; `MIGRATION_4_5` em `Migrations.kt` e `AppDatabase` v5.
- **`:feature:cards`:** Novo módulo Compose/MVVM usando exclusivamente componentes do Design System (`:core:ui`): `CardsListScreen`, `CardFormScreen`, `CardDetailScreen`, `CardPurchaseFormScreen`, `CardInvoiceDetailScreen`, `CardPaymentScreen`.
- **`:app`:** Registro de rotas em `AppNavHost.kt` e inclusão de `:feature:cards` em `settings.gradle.kts` e `app/build.gradle.kts`.

---

## 2. Modelo de Dados Proposto (Room v5)

- **`credit_cards`**: `id`, `name`, `institution`, `brand`, `totalLimitCents`, `closingDay`, `dueDay`, `colorArgb`, `iconKey`, `description`, `status`, `createdAt`, `archivedAt`.
- **`card_invoices`**: `id`, `cardId` (FK), `referenceYearMonth` (`YYYY-MM`), `closingEpochDay`, `dueEpochDay`, `status` (`OPEN`, `CLOSED`, `PAID`, `PARTIALLY_PAID`, `OVERDUE`), `paidCents`, `createdAt`.
- **`card_purchases`**: `id`, `cardId` (FK), `categoryId` (FK), `description`, `merchant`, `totalAmountCents`, `installmentsCount`, `purchaseEpochDay`, `notes`, `status` (`ACTIVE`, `CANCELLED`), `createdAt`.
- **`card_installments`**: `id`, `purchaseId` (FK), `invoiceId` (FK), `installmentNumber`, `totalInstallments`, `amountCents`, `status` (`ACTIVE`, `CANCELLED`, `REFUNDED`).
- **`card_payments`**: `id`, `invoiceId` (FK), `accountId` (FK), `ledgerEntryId` (FK para `ledger_entries`), `amountCents`, `paymentEpochDay`, `notes`, `createdAt`.

---

## 3. Estratégia de Integração e Migração

- **Integração sem dupla contabilização:** `LedgerEntryKind` ganha `CARD_PAYMENT`. Quando o usuário paga uma fatura, `CardDao` insere em `ledger_entries` (`kind = CARD_PAYMENT`, `amountCents = -paidCents`, `status = SETTLED`) e em `card_payments` na mesma `@Transaction`. Assim, `AccountDao` reduz o saldo da conta automaticamente, enquanto relatórios de despesas continuam olhando apenas `EXPENSE`.
- **Migração `MIGRATION_4_5`:** Cria as 5 novas tabelas e seus índices sem alterar tabelas das SPECs 001–004. Validada por `Migration4To5Test`.

---

## 4. Estratégia de Testes

- **Domínio:** `CardInstallmentCalculatorTest` (arredondamento e soma exata), `CardInvoiceCycleTest` (compras antes/no/após o fechamento), `CardLimitTest` (compras, parcelas futuras, pagamentos e estornos).
- **Dados:** `Migration4To5Test` e `CardDaoTest` (atomicidade de compra+parcelas e pagamento+ledger).
- **UI/Acessibilidade:** Testes de fluxo, TalkBack, `WindowWidthSizeClass` e temas Claro/Escuro.
