# SPEC 006 — Orçamentos e Planejamento Financeiro | Minhas Finanças

**Status:** Rascunho para aprovação  
**Data:** 2026-12-25  
**Dependências:** SPEC 001 (Fundação), SPEC 002 (Contas), SPEC 003 (Categorias), SPEC 004 (Receitas e Despesas), SPEC 005 (Cartões)  

---

## 1. Visão Geral e Objetivo

Permitir que o usuário planeje seus gastos por período (mensal, semanal ou personalizado), defina limites globais e por categoria/subcategoria de despesa, acompanhe a execução em tempo real comparando **planejado × realizado**, e consulte históricos e comparativos entre períodos, 100% offline.

---

## Clarifications

### Session 2026-12-25

- Q: Como os gastos de cartão devem ser contabilizados no orçamento? → A: Pela data da compra (à vista) ou data de vencimento da parcela, sem somar `CARD_PAYMENT` (Opção A).
- Q: O saldo não utilizado deve ser transportado para o próximo período (rollover)? → A: Não; cada período começa limpo (Opção A).
- Q: As notificações locais (Android 13+ `POST_NOTIFICATIONS`) devem ser incluídas na SPEC 006? → A: Apenas alertas visuais in-app na SPEC 006; notificações push locais em SPEC futura (Opção A).

## 2. Histórias de Usuário

- **US-01 (Criar Orçamento):** Criar orçamento mensal, semanal ou personalizado com nome, datas inicial/final, valor total planejado, limites por categoria e observações.
- **US-02 (Planejar por Categoria):** Definir limites individuais para categorias/subcategorias de despesa e visualizar planejado, realizado, restante e percentual consumido.
- **US-03 (Acompanhar Execução):** Visualizar na aba **Planejamento** o total planejado, total gasto, saldo disponível, percentual consumido e categorias próximas ou acima do limite.
- **US-04 (Alertas Visuais e Configuráveis):** Receber avisos visuais (50%, 75%, 90%, 100% e excedido) e, se aprovado, notificações locais respeitando permissões do Android.
- **US-05 (Histórico e Comparação):** Consultar orçamentos encerrados, comparar períodos e duplicar/reaproveitar limites de um orçamento anterior.

---

## 3. Requisitos Funcionais

- **RF-01 (Cadastro de Orçamento):** Nome (obrigatório), tipo de período (`MONTHLY`, `WEEKLY`, `CUSTOM`), data inicial e final (`startDate <= endDate`), valor total planejado (> 0 em centavos), observações opcionais e status (`ACTIVE`, `ARCHIVED`).
- **RF-02 (Limites por Categoria):** Lista de `BudgetCategoryLimit` associando `categoryId` (apenas `CategoryType.EXPENSE`) a `limitCents` (> 0). Categorias sem limite definido podem ser exibidas como "Sem limite" na visão detalhada se tiverem gastos no período.
- **RF-03 (Cálculo de Consumo — Regra Anti-Duplicidade):**
  - Soma despesas efetivas em `ledger_entries` (`kind = EXPENSE`, `status = SETTLED`) dentro do intervalo `[startDate, endDate]`.
  - **Cartões (SPEC 005):** Contabiliza compras/parcelas do cartão (`card_purchases` / `card_installments` com `status = ACTIVE`) **ou** apenas despesas diretas, **nunca** somando `CARD_PAYMENT` para evitar dupla contabilização.
  - Despesas `CANCELLED` são excluídas; edições refletem automaticamente.
- **RF-04 (Indicadores):** `remainingCents = plannedCents - spentCents`; `consumedPercent = (spentCents * 100.0) / plannedCents` (tratando `plannedCents == 0`).
- **RF-05 (Alertas):** Faixas padrão: `< 50%` (normal), `50%–74%` (atenção leve), `75%–89%` (atenção), `90%–99%` (crítico), `>= 100%` (excedido). Alertas visuais in-app; notificações push locais ficam para SPEC futura.
- **RF-06 (Duplicação e Histórico):** Permitir duplicar um orçamento anterior (copiando nome, tipo e limites por categoria) para um novo período.
- **RF-07 (Integridade Histórica):** Categorias arquivadas posteriormente continuam sendo exibidas nos orçamentos históricos sem perda de dados.

---

## 4. Requisitos Não Funcionais

- **RNF-01:** Valores monetários em `Long` (centavos); percentuais calculados de forma determinística.
- **RNF-02:** Operações de criação/edição/duplicação em `@Transaction` no Room.
- **RNF-03:** 100% offline, MVVM, Design System (`:core:ui`), TalkBack e responsividade (`WindowWidthSizeClass`).

---

## 5. Decisões Aprovadas

1. **Cartões no orçamento:** ✅ Aprovado — Opção A: pela data da compra (à vista) ou data de vencimento da parcela, sem somar `CARD_PAYMENT`.
2. **Rollover (transporte de saldo não utilizado):** ✅ Aprovado — Opção A: não transportar; cada período começa limpo.
3. **Notificações locais (Android 13+ `POST_NOTIFICATIONS`):** ✅ Aprovado — Opção A: apenas alertas visuais in-app na SPEC 006; notificações push locais em SPEC futura.

---

## 6. Fora do Escopo

Open Finance, importação automática, investimentos, pagamentos reais.

---

## Extensão aprovada — Capacidade de Gasto e Projeção Financeira (2026-12-26)

Decisões do proprietário:
1. Somente contas ativas entram no cálculo.
2. Receitas e despesas previstas (`PENDING`) são permitidas e não alteram o saldo até a efetivação.
3. Parcelas de cartão contam pela data de vencimento da fatura (regra já vigente).
4. Reserva mensal configurável pelo usuário.
5. Limite diário = disponível dividido pelos dias restantes, com os centavos no último dia.

Regras:
- `availableCents = saldo das contas ativas (SETTLED) - reserva mensal - despesas PENDING do mês - faturas em aberto com vencimento no mês`.
- `projectedEndBalanceCents = saldo das contas ativas + receitas PENDING do mês - despesas PENDING do mês - faturas em aberto com vencimento no mês`.
- Fatura em aberto: status diferente de `PAID`; saldo devedor = parcelas `ACTIVE` - `paidCents`.
- Efetivar lançamento `PENDING` muda o status para `SETTLED` e o saldo passa a considerar o valor.
- Simulação de compra à vista: desconta o valor do disponível, do limite diário e da sobra prevista.
- Simulação de compra no cartão: escolhe cartão ativo e número de parcelas; as parcelas são divididas como no registro real. Só as parcelas cuja fatura vence no mês de referência entram no disponível, no limite diário e na sobra prevista; as demais aparecem como "parcelas futuras".
- A reserva mensal é definida por mês (`monthly_reserves`, chave `yearMonth`); a reserva de um mês não altera outro.
- O mês de referência acompanha o dia do aparelho: a tela recalcula na virada do dia, sem precisar reabrir.
