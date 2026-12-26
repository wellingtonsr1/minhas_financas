# Especificação: Módulo de Categorias

**Feature Branch**: `003-categorias`

**Created**: 2026-12-25

**Status**: Review — decisões aprovadas, aguardando autorização de implementação

**Input**: "Criar SPEC 003 — Categorias: categorias e subcategorias para organizar
receitas e despesas."

**Fontes**: Constituição v1.1.0, Documento Mestre v1.2.0, AGENTS.md, `docs/design-system.md`,
`docs/validacao.md`, SPEC 001, SPEC 002.

**Base implementada**: SPEC 001 e SPEC 002. Existe Room versão 2 com contas,
transferências e lançamentos. O módulo de contas já está implementado. Não existe
tabela de categorias.

---

## Objetivo e Contexto

O Minhas Finanças precisa organizar receitas e despesas por categoria. Esta SPEC cria o
módulo de categorias e subcategorias: cadastro, edição, listagem, pesquisa, filtros,
arquivamento e reativação.

As categorias serão usadas pelos lançamentos da SPEC 004. Por isso, esta SPEC define a
estrutura de dados e as regras de integridade, sem criar lançamentos.

O módulo é offline, segue o Design System da SPEC 001 e funciona em celulares e tablets.

---

## Escopo e Fora de Escopo

### Dentro do escopo

1. Cadastro de categorias em quantidade ilimitada.
2. Separação entre categorias de receitas e despesas.
3. Suporte a subcategorias (um nível abaixo da categoria).
4. Cadastro de categorias e subcategorias personalizadas.
5. Edição de nome, cor e ícone.
6. Listagem, pesquisa e filtros.
7. Ordenação manual ou por nome.
8. Arquivamento e reativação, com preservação do histórico.
9. Categorias sugeridas pelo aplicativo na primeira execução (opcional, a aprovar).
10. Migração do Room de 2 para 3 sem perda de dados.

### Fora do escopo

- Cadastro de receitas e despesas (SPEC 004).
- Parcelamentos e recorrências (SPEC 004).
- Relatórios financeiros (SPEC 014).
- Exclusão definitiva de categoria (decisão pendente, ver seção de decisões).
- Importação de extratos bancários e conciliação automática (fora do escopo — controle
  manual).
- Segurança e backup (SPEC 015).

---

## Decisões Aprovadas

Todas as decisões foram aprovadas em 2026-12-25, conforme as recomendações.

- **D-CAT-1**: Apenas um nível (categoria → subcategoria).
- **D-CAT-2**: Tipo fixo (receita ou despesa).
- **D-CAT-3**: Sem exclusão definitiva; apenas arquivar.
- **D-CAT-4**: Criar conjunto padrão de categorias na primeira execução.
- **D-CAT-5**: Ordem manual, com opção alfabética.

---

## Clarifications

### Session 2026-12-25

- Q: Haverá subcategorias aninhadas em vários níveis? → A: Apenas um nível
  (categoria → subcategoria). (D-CAT-1)
- Q: Categorias podem ser compartilhadas entre receitas e despesas? → A: Tipo fixo
  (receita ou despesa). (D-CAT-2)
- Q: A exclusão definitiva será permitida? → A: Não. Apenas arquivar. (D-CAT-3)
- Q: O aplicativo criará categorias sugeridas? → A: Sim, conjunto padrão. (D-CAT-4)
- Q: A ordenação será manual? → A: Manual, com opção alfabética. (D-CAT-5)

---

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Cadastrar categoria (Priority: P1)

O usuário abre Categorias, escolhe receita ou despesa, toca em Nova categoria, informa
nome, cor e ícone e salva. A categoria aparece na lista.

**Why this priority**: Sem cadastro não há organização de lançamentos.

**Independent Test**: Criar uma categoria de despesa e conferir a lista.

**Acceptance Scenarios**:

1. **Given** a lista de categorias de despesas aberta, **When** o usuário salva uma
   categoria válida, **Then** a categoria aparece na lista.
2. **Given** o formulário com nome vazio, **When** o usuário tenta salvar, **Then** vê
   o erro no campo e nada é gravado.
3. **Given** um nome já existente no mesmo tipo, **When** o usuário salva, **Then** vê
   aviso e pode confirmar.
4. **Given** o formulário alterado, **When** o usuário cancela, **Then** vê a
   confirmação de descarte.

### User Story 2 - Criar subcategoria (Priority: P2)

O usuário abre uma categoria e cria uma subcategoria vinculada a ela.

**Why this priority**: Refina a organização.

**Independent Test**: Criar uma subcategoria em uma categoria existente.

**Acceptance Scenarios**:

1. **Given** uma categoria ativa, **When** o usuário cria uma subcategoria, **Then** a
   subcategoria aparece vinculada à categoria.
2. **Given** uma subcategoria, **When** a categoria pai é arquivada, **Then** a
   subcategoria também é arquivada (ou bloqueada, decisão pendente).

### User Story 3 - Editar categoria (Priority: P2)

O usuário altera nome, cor ou ícone de uma categoria.

**Why this priority**: Mantém a organização atualizada.

**Independent Test**: Editar o nome e conferir a lista.

**Acceptance Scenarios**:

1. **Given** uma categoria, **When** o usuário altera o nome e salva, **Then** o novo
   nome aparece na lista e no histórico associado.

### User Story 4 - Arquivar e reativar (Priority: P2)

O usuário arquiva uma categoria inativa. O histórico permanece. A categoria pode ser
reativada.

**Why this priority**: Evita perda de dados históricos.

**Independent Test**: Arquivar e reativar uma categoria.

**Acceptance Scenarios**:

1. **Given** uma categoria sem lançamentos, **When** o usuário arquiva, **Then** ela sai
   da lista padrão e aparece em Arquivadas.
2. **Given** uma categoria arquivada, **When** o usuário reativa, **Then** ela volta à
   lista ativa.

### User Story 5 - Pesquisar e filtrar (Priority: P3)

O usuário pesquisa por nome e filtra por tipo, status e ordenação.

**Why this priority**: Facilita o uso com muitas categorias.

**Independent Test**: Pesquisar por um termo e conferir o resultado.

**Acceptance Scenarios**:

1. **Given** a lista com categorias, **When** o usuário digita um termo, **Then** apenas
   categorias cujo nome contém o termo aparecem.
2. **Given** o filtro de tipo receita, **When** aplicado, **Then** apenas categorias de
   receita aparecem.

---

### Edge Cases

- Nome vazio ou apenas espaços: bloqueado.
- Nome com mais de 40 caracteres: bloqueado.
- Nome duplicado no mesmo tipo e nível: aviso, permite salvar.
- Cor ou ícone não selecionados: usa padrão.
- Arquivar categoria com subcategorias: arquiva em cascata (decisão pendente).
- Reativar categoria pai não reativa subcategorias automaticamente (decisão pendente).
- Categoria sugerida arquivada pelo usuário não é recriada.

---

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O aplicativo MUST permitir cadastrar categorias em quantidade ilimitada.
- **FR-002**: Cada categoria MUST ter tipo (receita ou despesa).
- **FR-003**: Cada categoria MUST ter nome, cor e ícone.
- **FR-004**: O aplicativo MUST permitir subcategorias vinculadas a uma categoria pai.
- **FR-005**: O aplicativo MUST validar nome não vazio e com no máximo 40 caracteres.
- **FR-006**: O aplicativo MUST avisar sobre nome duplicado no mesmo tipo e nível, mas
  permitir salvar.
- **FR-007**: O aplicativo MUST permitir editar nome, cor e ícone.
- **FR-008**: O aplicativo MUST permitir arquivar e reativar categorias.
- **FR-009**: O arquivamento MUST preservar o histórico vinculado.
- **FR-010**: O aplicativo MUST permitir pesquisa por nome.
- **FR-011**: O aplicativo MUST permitir filtros por tipo e status.
- **FR-012**: O aplicativo MUST permitir ordenação manual e alfabética.
- **FR-013**: O aplicativo MUST exibir estados de carregamento, vazio e erro.
- **FR-014**: O aplicativo MUST funcionar offline.

### Non-Functional Requirements

- **NFR-001**: Operações de banco fora da thread principal.
- **NFR-002**: Listagem com até 500 categorias em menos de 200 ms.
- **NFR-003**: Compatível com celulares e tablets.
- **NFR-004**: Acessibilidade: contraste mínimo 4,5:1, alvos de toque 48 dp.
- **NFR-005**: Tema claro e escuro.

### Key Entities

- **Category**: id, name, type (income/expense), parentId (nullable), colorArgb, iconKey,
  status (active/archived), sortOrder, createdAt, archivedAt.
- **CategoryType**: enum income, expense.

---

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Usuário cria uma categoria em menos de 30 segundos.
- **SC-002**: Lista de até 500 categorias renderiza em menos de 200 ms.
- **SC-003**: 95% dos usuários completam o cadastro na primeira tentativa.
- **SC-004**: Nenhuma perda de dados na migração Room 2 → 3.

---

## Assumptions

- A migração Room será de versão 2 para 3, preservando contas e lançamentos.
- As categorias sugeridas (se aprovado) serão criadas na primeira execução.
- A exclusão definitiva não será permitida nesta SPEC (recomendação).
- O nível de subcategoria será de um nível (recomendação).

---

## Dependências

- SPEC 001 (fundação, tema, componentes).
- SPEC 002 (contas, Room v2).

---

## Riscos

- Arquivamento em cascata pode surpreender o usuário; requer confirmação.
- Categorias sugeridas podem não agradar; devem ser editáveis/arquiváveis.
- Migração de esquema deve preservar dados existentes.

