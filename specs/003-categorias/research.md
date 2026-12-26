# Research — SPEC 003 Categorias

## Decisões técnicas

### 1. Estrutura de subcategorias

- **Decisão**: um nível (categoria → subcategoria), aprovado.
- **Rationale**: suficiente para a maioria dos usuários; evita complexidade na UI e na
  migração.
- **Alternativas**: níveis ilimitados (árvore) — rejeitada por complexidade.

### 2. Tipo de categoria

- **Decisão**: tipo fixo (receita ou despesa), aprovado.
- **Rationale**: clareza na listagem e nos filtros.
- **Alternativas**: categoria compartilhada — rejeitada por ambiguidade.

### 3. Exclusão definitiva

- **Decisão**: não permitir exclusão; apenas arquivar, aprovado.
- **Rationale**: preserva histórico e consistência com contas.
- **Alternativas**: excluir se sem lançamentos — rejeitada por inconsistência.

### 4. Categorias sugeridas

- **Decisão**: criar conjunto padrão na primeira execução, aprovado.
- **Rationale**: melhora a experiência inicial.
- **Alternativas**: começar vazio — rejeitada por atrito inicial.

### 5. Ordenação

- **Decisão**: ordem manual com opção alfabética, aprovado.
- **Rationale**: flexibilidade para o usuário.
- **Alternativas**: apenas alfabética — rejeitada por falta de controle.