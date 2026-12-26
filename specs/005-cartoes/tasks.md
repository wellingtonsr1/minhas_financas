# Tarefas — SPEC 005: Cartões de Crédito

**Total planejado:** 20 tarefas em 5 fases  

## Fase 1 — Domínio (`:core:domain`)
- [ ] **T01:** Criar modelos `CreditCard`, `CardPurchase`, `CardInstallment`, `CardInvoice`, `CardPayment` e enums (`CardBrand`, `CardInvoiceStatus`).
- [ ] **T02:** Adicionar `CARD_PAYMENT` em `LedgerEntryKind`.
- [ ] **T03:** Criar `CardRepository` e calculadoras puras de parcelamento (soma exata) e ciclo de fatura (fechamento/vencimento).
- [ ] **T04:** Implementar casos de uso (`CreateCard`, `UpdateCard`, `ArchiveCard`, `RegisterCardPurchase`, `CancelCardPurchase`, `PayCardInvoice`).
- [ ] **T05:** Criar testes unitários de parcelamento, arredondamento, ciclo de fechamento e cálculo de limite.

## Fase 2 — Dados e Migração (`:core:data`)
- [ ] **T06:** Criar entidades Room (`CreditCardEntity`, `CardInvoiceEntity`, `CardPurchaseEntity`, `CardInstallmentEntity`, `CardPaymentEntity`).
- [ ] **T07:** Implementar `MIGRATION_4_5` em `Migrations.kt`, atualizar `AppDatabase` para `version = 5` e gerar schema `5.json`.
- [ ] **T08:** Criar `CardDao` com operações transacionais (compra+parcelas, pagamento+ledger, estorno).
- [ ] **T09:** Implementar `CardRepositoryImpl` e `CardsModule` (Hilt).
- [ ] **T10:** Criar `Migration4To5Test` e `CardDaoTest` (integridade de saldos e faturas).

## Fase 3 — Interface (`:feature:cards`)
- [ ] **T11:** Criar módulo `:feature:cards` (`build.gradle.kts`, `settings.gradle.kts`, `:app`).
- [ ] **T12:** Implementar `CardsListScreen` (cartões ativos/arquivados, limite utilizado/disponível).
- [ ] **T13:** Implementar `CardFormScreen` (cadastro e edição).
- [ ] **T14:** Implementar `CardDetailScreen` (resumo, limite, faturas e compras).
- [ ] **T15:** Implementar `CardPurchaseFormScreen` (compra à vista/parcelada, categoria de despesa).
- [ ] **T16:** Implementar `CardInvoiceDetailScreen` e `CardPaymentScreen` (pagamento integral/parcial e histórico).

## Fase 4 — Navegação (`:app`)
- [ ] **T17:** Registrar rotas de `:feature:cards` em `AppNavHost.kt`.

## Fase 5 — Validação e Documentação
- [ ] **T18:** Validar Design System (`:core:ui`), TalkBack, responsividade e temas Claro/Escuro.
- [ ] **T19:** Executar suíte completa de testes unitários e de migração.
- [ ] **T20:** Atualizar `docs/validacao.md`.
