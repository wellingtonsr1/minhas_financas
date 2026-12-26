# SPEC 005 — Cartões de Crédito | Minhas Finanças

**Status:** Rascunho para aprovação  
**Data:** 2026-12-25  
**Dependências:** SPEC 001 (Fundação), SPEC 002 (Contas), SPEC 003 (Categorias), SPEC 004 (Receitas e Despesas)  

---

## 1. Visão Geral e Objetivo

Esta especificação define o gerenciamento completo de **cartões de crédito**, **compras à vista e parceladas**, **faturas**, **limites** e **pagamentos/estornos** no aplicativo **Minhas Finanças**, de forma 100% manual e offline, integrando-se às contas (SPEC 002), categorias (SPEC 003) e lançamentos (SPEC 004) sem dupla contabilização.

---

## 2. Histórias de Usuário

- **US-01 (Gerenciar Cartões):** Cadastrar, editar e arquivar múltiplos cartões (inclusive da mesma instituição), definindo limite total, dia de fechamento e dia de vencimento.
- **US-02 (Registrar Compras):** Registrar compras à vista ou parceladas (1x a Nx), informando valor total, cartão, data, categoria/subcategoria de despesa, estabelecimento e observações.
- **US-03 (Acompanhar Parcelamentos):** Visualizar a distribuição das parcelas nas faturas futuras, com soma exata ao valor total e histórico completo.
- **US-04 (Consultar Faturas):** Visualizar faturas aberta, fechada, paga, parcialmente paga e vencida, bem como o histórico de faturas anteriores.
- **US-05 (Pagar Fatura):** Registrar pagamento integral ou parcial da fatura usando uma conta ativa, reduzindo o saldo da conta sem duplicar as compras como novas despesas.
- **US-06 (Acompanhar Limite):** Visualizar limite total, utilizado (faturas em aberto + parcelas futuras) e disponível em tempo real.
- **US-07 (Estornos e Cancelamentos):** Cancelar compras/parcelas futuras e registrar estornos/créditos na fatura preservando a rastreabilidade.

---

## 3. Requisitos Funcionais

- **RF-01 (Cadastro de Cartão):** Nome (obrigatório), instituição emissora, bandeira, limite total (> 0 em centavos), dia de fechamento (1–31), dia de vencimento (1–31), cor, ícone, status (`ACTIVE`/`ARCHIVED`), data de cadastro e descrição opcional.
- **RF-02 (Compras no Cartão):** Descrição (obrigatória), valor total (> 0), cartão ativo, data da compra, categoria de despesa ativa (`CategoryType.EXPENSE`), estabelecimento opcional, observações opcionais e quantidade de parcelas (`>= 1`).
- **RF-03 (Parcelamento Exato):** Dividir `totalAmountCents / installmentsCount` e atribuir o resto (`totalAmountCents % installmentsCount`) à **primeira parcela** (ou última, conforme decisão aprovada), garantindo `SUM(installments) == totalAmountCents`.
- **RF-04 (Geração de Faturas):** Agrupar parcelas por ciclo de faturamento (`closingDay` / `dueDay`). Compras realizadas **após o fechamento** entram na fatura do ciclo seguinte.
- **RF-05 (Status da Fatura):** `OPEN` (aberta), `CLOSED` (fechada), `PAID` (paga), `PARTIALLY_PAID` (parcialmente paga, se aprovado) e `OVERDUE` (vencida).
- **RF-06 (Pagamento de Fatura):** Selecionar conta ativa, valor pago (> 0) e data. Gera um lançamento de liquidação vinculado à conta (`CARD_PAYMENT` em `ledger_entries`, reduzindo o saldo da conta) **sem** contabilizar as compras novamente como `EXPENSE` nos relatórios de despesas.
- **RF-07 (Cálculo de Limite):** `usedLimitCents = SUM(parcelas não pagas e não canceladas)` e `availableLimitCents = totalLimitCents - usedLimitCents`.
- **RF-08 (Estornos e Cancelamentos):** Cancelamento lógico de compra/parcelas futuras (`CANCELLED`) ou registro de crédito/estorno na fatura (`REFUND`), recompondo o limite disponível.

---

## 4. Requisitos Não Funcionais

- **RNF-01:** Valores em `Long` (centavos); proibido `Float`/`Double`.
- **RNF-02:** Operações de compra+parcelas, pagamento+ledger e estorno em `@Transaction` atômica no Room.
- **RNF-03:** 100% offline, MVVM, Design System (`:core:ui`), TalkBack e responsividade (`WindowWidthSizeClass`).

---

## 5. Decisões Aprovadas (Clarificação)

1. **Arredondamento de parcelas:** Centavos restantes alocados na **primeira parcela**.
2. **Pagamento parcial:** Permitido (`PARTIALLY_PAID`) na SPEC 005.
3. **Cancelamento em fatura paga:** Gera **crédito/estorno automático na fatura aberta atual**.
4. **Representação no `ledger_entries`:** Novo tipo `LedgerEntryKind.CARD_PAYMENT`, distinto de `EXPENSE`, evitando dupla contabilização nos relatórios.

---

## 6. Fora do Escopo

Open Finance, conexão bancária, importação automática de faturas, pagamentos reais, PIX/TED.
