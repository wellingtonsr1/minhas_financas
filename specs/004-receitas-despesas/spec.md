# SPEC 004 — Receitas e Despesas | Minhas Finanças

**Status:** Rascunho para aprovação  
**Data:** 2026-12-25  
**Dependências:** SPEC 001 (Fundação), SPEC 002 (Contas e Transferências), SPEC 003 (Categorias)  

---

## 1. Visão Geral e Objetivo

Esta especificação define o gerenciamento completo de **receitas e despesas** manuais no aplicativo **Minhas Finanças**, integrando-se diretamente às contas (`accounts` e `ledger_entries` da SPEC 002) e às categorias/subcategorias (`categories` da SPEC 003), além de complementar o ciclo de vida das **transferências internas** iniciadas na SPEC 002.

O controle financeiro é **100% manual e offline**. Nenhuma operação bancaria real, Open Finance ou importação automática faz parte desta especificação.

---

## 2. Histórias de Usuário

### US-01: Registrar Receita
**Como** usuário, **quero** registrar uma receita manualmente informando valor, conta de destino, categoria e data, **para** acompanhar minhas entradas e ver o saldo da conta atualizado.
- **Critérios de Aceitação:**
  - Valor deve ser maior que zero (`amountCents > 0`), armazenado em centavos (`Long`).
  - Conta de destino deve ser uma conta ativa (`AccountStatus.ACTIVE`).
  - Categoria deve ser compatível com `CategoryType.INCOME` e estar ativa no momento do cadastro.
  - Ao confirmar, um registro é criado em `ledger_entries` com `kind = INCOME` e `amountCents > 0`, refletindo imediatamente no saldo da conta.

### US-02: Registrar Despesa
**Como** usuário, **quero** registrar uma despesa manualmente informando valor, conta de origem, categoria e data, **para** controlar meus gastos e manter o saldo da conta atualizado.
- **Critérios de Aceitação:**
  - Valor deve ser maior que zero na entrada do usuário, armazenado como `amountCents < 0` em `ledger_entries` com `kind = EXPENSE`.
  - Conta de origem deve estar ativa.
  - Categoria deve ser compatível com `CategoryType.EXPENSE` e estar ativa.
  - Ao confirmar, o saldo da conta é reduzido de forma atômica.

### US-03: Consultar e Filtrar Movimentações
**Como** usuário, **quero** visualizar minhas movimentações em ordem cronológica com filtros e busca, **para** encontrar rapidamente qualquer lançamento.
- **Critérios de Aceitação:**
  - Exibição agrupada por dia (cabeçalho de data) em ordem decrescente por padrão.
  - Identificação visual clara entre receita (positivo/verde), despesa (negativo/vermelho) e transferência (neutro/azul).
  - Filtros combináveis: tipo (Todas, Receitas, Despesas, Transferências), período (Mês atual, Mês anterior, Personalizado), conta, categoria e busca textual por descrição/observação.
  - Estado vazio amigável com CTA para novo lançamento ou limpeza de filtros.

### US-04: Visualizar Detalhes da Movimentação
**Como** usuário, **quero** tocar em uma movimentação para ver todos os seus dados em modo leitura, **para** conferir informações e acessar ações de edição, cancelamento ou estorno.
- **Critérios de Aceitação:**
  - Tela em modo somente leitura (sem campos de formulário editáveis).
  - Exibe valor, tipo, status, descrição, conta(s), categoria/subcategoria, data de competência, data de pagamento/recebimento (se aplicável), observações e carimbos de criação/atualização.
  - Ações disponíveis conforme o tipo e status (Editar, Cancelar/Estornar).

### US-05: Editar Receita ou Despesa
**Como** usuário, **quero** editar um lançamento existente, **para** corrigir valores, datas, contas, categorias ou descrições.
- **Critérios de Aceitação:**
  - Alterações com impacto financeiro (valor, conta ou tipo) exigem confirmação explícita do usuário.
  - A atualização ocorre em transação atômica no Room, sem gerar registros duplicados em `ledger_entries`.
  - Se a conta for alterada, o saldo da conta anterior e o da nova conta refletem a mudança corretamente.
  - Registros cancelados não podem ser editados.

### US-06: Cancelar / Excluir Movimentação
**Como** usuário, **quero** cancelar ou excluir um lançamento errado, **para** remover seu efeito financeiro do meu saldo.
- **Critérios de Aceitação:**
  - Exige diálogo de confirmação explícito informando o impacto no saldo.
  - Reverte o impacto financeiro no saldo da conta de forma atômica.

### US-07: Gerenciar Transferências Internas (Complementação da SPEC 002)
**Como** usuário, **quero** visualizar detalhes, editar, cancelar ou estornar transferências internas, **para** corrigir erros entre minhas contas sem duplicar débitos ou créditos.
- **Critérios de Aceitação:**
  - Edição atualiza `transfers` e os dois registros vinculados em `ledger_entries` (`TRANSFER_OUT` e `TRANSFER_IN`) na mesma transação.
  - Cancelamento/estorno reverte ambos os lançamentos simultaneamente.
  - Não permite selecionar a mesma conta como origem e destino.

---

## 3. Requisitos Funcionais

- **RF-01 (Cadastro de Receita):** Permitir informar descrição (obrigatória, máx. 120 caracteres), valor (> 0), conta de destino ativa, categoria de receita ativa (e subcategoria opcional vinculada), data de competência, data de recebimento opcional, observações opcionais (máx. 500 caracteres).
- **RF-02 (Cadastro de Despesa):** Permitir informar descrição (obrigatória, máx. 120 caracteres), valor (> 0), conta de origem ativa, categoria de despesa ativa (e subcategoria opcional vinculada), data de competência, data de pagamento opcional, observações opcionais (máx. 500 caracteres).
- **RF-03 (Status de Liquidação — Avaliação):** Por padrão, lançamentos nascem como **Realizado/Pago/Recebido** (`SETTLED`). Suporte a status **Pendente** (`PENDING`) fica previsto no modelo de dados (`status`), mas sua ativação na UI depende de aprovação do proprietário (ver Seção 10).
- **RF-04 (Listagem Cronológica):** Exibir movimentações da aba `Movimentações` agrupadas por dia, com resumo do período (total de receitas, total de despesas e resultado líquido do filtro, excluindo transferências internas).
- **RF-05 (Filtros e Pesquisa):** Suportar filtros por tipo, período, conta, categoria e busca por texto na descrição/observação, além de ordenação (mais recente primeiro / mais antigo primeiro / maior valor).
- **RF-06 (Detalhes):** Exibir todos os metadados da movimentação em layout de leitura, respeitando o Design System.
- **RF-07 (Edição):** Permitir editar todos os campos de receitas e despesas ativas. Mudanças em valor, conta ou tipo exigem confirmação.
- **RF-08 (Cancelamento/Exclusão):** Reverter o impacto no saldo e preservar a integridade referencial (ver alternativas na Seção 5).
- **RF-09 (Transferências Internas):** Complementar a SPEC 002 com tela de detalhes, edição e cancelamento/estorno atômico dos pares `TRANSFER_OUT` / `TRANSFER_IN`.
- **RF-10 (Integridade Histórica):** Contas ou categorias arquivadas posteriormente continuam sendo exibidas nos lançamentos históricos com indicação visual de arquivada, mas não podem ser selecionadas em novos lançamentos.

---

## 4. Requisitos Não Funcionais

- **RNF-01 (Precisão Monetária):** Todos os valores em `Long` (centavos). Proibido `Float` ou `Double` para cálculos financeiros.
- **RNF-02 (Atomicidade):** Toda operação de criação, edição, cancelamento ou estorno deve ocorrer dentro de `@Transaction` no Room.
- **RNF-03 (Desempenho):** Listagem paginada ou reativa via `Flow` com índices adequados em `occurredOnEpochDay`, `accountId`, `categoryId` e `status`.
- **RNF-04 (Offline):** Funcionamento 100% local sem chamadas de rede.
- **RNF-05 (Acessibilidade):** Suporte completo a TalkBack (`contentDescription` em ícones, `semantics` em valores e cabeçalhos) e áreas de toque mínimas de 48dp.
- **RNF-06 (Responsividade):** Adaptação para `Compact`, `Medium` e `Expanded` (celulares e tablets) usando `WindowWidthSizeClass`.
- **RNF-07 (Temas):** Suporte integral a temas Claro e Escuro conforme `docs/design-system.md`.

---

## 5. Exclusão e Cancelamento — Alternativas Avaliadas

| Alternativa | Comportamento | Consequências | Recomendação |
| :--- | :--- | :--- | :--- |
| **A. Exclusão Física (`DELETE`)** | Remove o registro de `ledger_entries` do banco. | Saldo é recalculado automaticamente; porém perde-se qualquer rastro de auditoria/histórico. | **Não recomendada** para lançamentos financeiros. |
| **B. Exclusão Lógica (`SOFT_DELETE`)** | Marca `status = DELETED` e oculta da listagem padrão; `AccountDao` ignora registros não ativos no cálculo de saldo. | Preserva integridade referencial e evita perda acidental, mas usuário não vê que foi cancelado. | Aceitável, mas inferior ao cancelamento explícito. |
| **C. Cancelamento (`CANCELLED`) + Estorno opcional** | Marca `status = CANCELLED` (ou gera lançamento de estorno para transferências) e exclui do cálculo de saldo. Mantém visível quando filtrado ou com badge "Cancelado". | Preserva 100% do histórico, reverte o saldo com segurança e permite auditoria clara. | **Recomendada** (adotada como padrão na SPEC, sujeita à aprovação). |

---

## 6. Integração com Contas e Categorias

### 6.1. Contas (`accounts` e `ledger_entries`)
- Reutiliza integralmente a tabela `ledger_entries` criada na SPEC 002.
- `AccountDao` deve considerar apenas lançamentos com `status = 'SETTLED'` (ou `ACTIVE`) ao calcular `balanceCents`, garantindo que lançamentos cancelados (`CANCELLED`) ou pendentes (`PENDING`) não alterem o saldo disponível.
- Transferências internas (`TRANSFER_IN` / `TRANSFER_OUT`) continuam excluídas dos totais de receitas e despesas nos resumos.

### 6.2. Categorias (`categories`)
- `ledger_entries` passa a referenciar `categoryId` (nullable apenas para transferências internas, obrigatório para `INCOME` e `EXPENSE`) com `ForeignKey(..., onDelete = ForeignKey.RESTRICT)`.
- Validação de domínio impede associar categoria `INCOME` a uma `EXPENSE` e vice-versa.
- Subcategorias: como `Category` já possui `parentId`, o usuário pode selecionar uma categoria pai ou uma subcategoria filha; o `categoryId` salvo aponta para a categoria escolhida.

---

## 7. Recursos Adicionais Avaliados (Escopo vs. Futuro)

| Recurso | Decisão Proposta | Justificativa |
| :--- | :--- | :--- |
| **Despesas/Receitas Recorrentes** | **SPEC Futura** | Exige motor de recorrência, regras de geração automática/manual e tratamento de séries. |
| **Parcelamento de Despesas** | **SPEC Futura** | Exige geração de múltiplos lançamentos vinculados (`installmentGroupId`, parcela X/N) e edição em lote. |
| **Previstas vs. Realizadas (`PENDING` / `SETTLED`)** | **Preparar modelo na SPEC 004; UI sob aprovação** | Coluna `status` no banco já suporta `PENDING` e `SETTLED` sem custo de migração futura. |
| **Anexos / Comprovantes** | **SPEC Futura** | Envolve permissões de câmera/galeria, armazenamento seguro de arquivos e impacto no backup. |
| **Duplicação de Lançamentos** | **SPEC 004 (Opcional simples)** | Botão "Duplicar" na tela de detalhes abre o formulário pré-preenchido com data atual. Baixo custo. |
| **Histórico de Alterações (Audit Log)** | **SPEC Futura** | Tabela dedicada de auditoria adicionaria complexidade desnecessária ao núcleo atual. |

---

## 8. Fora do Escopo

- Open Finance, conexão bancária, login em bancos, importação automática de extratos (OFX/CSV), sincronização em nuvem, execução de PIX/TED ou pagamentos reais.

---

## 9. Decisões Aprovadas (Clarificação)

1. **Exclusão/Cancelamento:** Aprovado **Cancelamento lógico (`CANCELLED`)**, preservando histórico e revertendo o impacto no saldo.
2. **Exibição de Cancelados:** Ocultos na listagem padrão, com opção de filtro para exibir lançamentos cancelados.
3. **Status Pendente (`PENDING`):** Todos os lançamentos serão criados como realizados (`SETTLED`) na UI da SPEC 004; a coluna `status` já fica preparada no banco para uso futuro.
4. **Duplicação Rápida:** Aprovada a inclusão do atalho **"Duplicar"** na tela de detalhes, abrindo o formulário pré-preenchido com a data atual.
