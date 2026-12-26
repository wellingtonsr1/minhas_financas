# Quickstart — SPEC 006: Orçamentos e Planejamento Financeiro

**Pré-requisitos:** SPECs 001–005 implementadas; Room v6 migrado; app instalado.

## Cenários de validação

1. **Criar orçamento mensal**
   - Abrir Planejamento → Novo orçamento.
   - Informar nome, período mensal, datas, valor total > 0.
   - Adicionar limites por categoria de despesa.
   - Salvar; conferir na lista.

2. **Acompanhar execução**
   - Registrar despesas no período.
   - Abrir detalhe do orçamento; conferir planejado, gasto, restante, percentual e faixa de alerta.

3. **Alertas visuais**
   - Atingir 50%, 75%, 90%, 100%; conferir mudança de faixa visual.

4. **Cartão (anti-duplicidade)**
   - Registrar compra de cartão no período; conferir que o gasto aparece uma vez e `CARD_PAYMENT` não é somado.

5. **Duplicar orçamento**
   - Duplicar orçamento anterior para novo período; conferir cópia de nome, tipo e limites.

6. **Histórico**
   - Arquivar orçamento; conferir em Histórico; categorias arquivadas continuam exibidas.

7. **Migração**
   - Atualizar APK de v5 para v6; conferir preservação de contas, lançamentos, categorias e cartões.

## Comandos
- Testes unitários: `./gradlew :core:domain:test`
- Testes de migração: `./gradlew :core:data:connectedAndroidTest`
- Build: `./gradlew assembleRelease`