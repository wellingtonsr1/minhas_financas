# Checklist de Qualidade — SPEC 004: Receitas e Despesas

## Completude da Especificação
- [x] Visão geral, objetivos e escopo manual/offline definidos
- [x] Histórias de usuário com critérios de aceitação verificáveis (US-01 a US-07)
- [x] Requisitos funcionais (RF-01 a RF-10) e não funcionais (RNF-01 a RNF-07) documentados
- [x] Alternativas de exclusão/cancelamento avaliadas e decisão aprovada
- [x] Recursos adicionais avaliados (escopo SPEC 004 vs. SPECs futuras)
- [x] Decisões de clarificação registradas em `spec.md`

## Regras Financeiras e Banco de Dados
- [x] Valores monetários em centavos (`Long`), sem ponto flutuante
- [x] Operações de criação, edição, cancelamento e estorno previstas em `@Transaction`
- [x] Integração com `ledger_entries` e `AccountDao` sem duplicação de tabelas
- [x] Integração com `categories` via `ForeignKey` (`RESTRICT`) e validação de tipo (`INCOME`/`EXPENSE`)
- [x] Migração Room `MIGRATION_3_4` planejada com preservação de dados e `Migration3To4Test`

## Arquitetura, UX/UI e Testes
- [x] Arquitetura MVVM + Clean Architecture modular (`:core:domain`, `:core:data`, `:feature:transactions`, `:app`)
- [x] Design System (`docs/design-system.md`), acessibilidade (TalkBack) e responsividade (`WindowWidthSizeClass`) contemplados
- [x] Estratégia de testes unitários, DAO/migração e UI definida em `plan.md` e `tasks.md`
