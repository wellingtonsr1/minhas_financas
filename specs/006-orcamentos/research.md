# Research — SPEC 006: Orçamentos e Planejamento Financeiro

**Data:** 2026-12-25  
**Base:** `specs/006-orcamentos/spec.md`, `specs/006-orcamentos/plan.md`

## Decisões Técnicas

### D1. Contabilização de gastos de cartão
- **Decisão:** Pela data da compra (à vista) ou data de vencimento da parcela, sem somar `CARD_PAYMENT`.
- **Motivo:** Visão completa do consumo real; evita dupla contagem.
- **Alternativas:** Apenas despesas diretas (`EXPENSE` em `ledger_entries`) — rejeitada por subestimar o consumo do cartão.

### D2. Rollover
- **Decisão:** Não transportar saldo não utilizado; cada período começa limpo.
- **Motivo:** Simplifica implementação e evita confusão.
- **Alternativas:** Rollover opcional por orçamento — rejeitado por complexidade adicional.

### D3. Notificações
- **Decisão:** Apenas alertas visuais in-app na SPEC 006; notificações push locais em SPEC futura.
- **Motivo:** Reduz escopo e complexidade de permissões (Android 13+ `POST_NOTIFICATIONS`).
- **Alternativas:** Incluir notificações locais — rejeitado por escopo.

### D4. Cálculo de consumo (anti-duplicidade)
- **Decisão:** Somar despesas efetivas em `ledger_entries` (`kind = EXPENSE`, `status = SETTLED`) dentro de `[startDate, endDate]`; cartão por data da compra/parcela; excluir `CANCELLED` e `CARD_PAYMENT`.
- **Motivo:** Regra já definida em RF-03; garante consistência com lançamentos.

### D5. Representação monetária
- **Decisão:** `Long` em centavos; percentuais via `(spentCents * 100.0) / plannedCents` com tratamento de `plannedCents == 0`.
- **Motivo:** Evita ponto flutuante para valores monetários (Constituição IV).

### D6. Migração
- **Decisão:** Room v5 → v6; criar tabelas `budgets` e `budget_category_limits`; preservar dados existentes.
- **Motivo:** Compatibilidade com versões anteriores (Constituição IX/XII).

### D7. Módulo de interface
- **Decisão:** Novo módulo `:feature:budgets` substituindo o placeholder `PlanejamentoScreen`.
- **Motivo:** Consistência com estrutura modular do projeto (SPEC 001–005).

## NEEDS CLARIFICATION Resolvidos

Todas as decisões pendentes da SPEC 006 (cartões, rollover, notificações) foram resolvidas na sessão de clarificação de 2026-12-25. Nenhum `NEEDS CLARIFICATION` remanescente.