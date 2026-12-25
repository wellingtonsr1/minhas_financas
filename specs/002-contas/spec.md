# Especificação: Módulo de Contas

**Feature Branch**: `002-contas`

**Created**: 2026-12-25

**Status**: Review — decisões aprovadas, aguardando autorização de implementação

**Input**: "Criar SPEC 002 — Módulo de Contas: cadastro, tipos, gerenciamento, saldos,
transferências entre contas, histórico e arquivamento."

**Fontes**: Constituição v1.1.0, Documento Mestre v1.1.0, AGENTS.md v1.1.0,
`docs/design-system.md`, `docs/validacao.md`, SPEC 001.

**Base implementada**: SPEC 001. Hoje existem `AppMetadata`, Room versão 1, tema,
componentes e navegação com os cinco destinos. Não existe tabela financeira.

---

## Objetivo e Contexto

O Minhas Finanças precisa organizar as contas financeiras do usuário. Esta SPEC cria o
módulo de contas: cadastro, edição, consulta, arquivamento, reativação, saldos,
transferências entre contas e histórico por conta.

O módulo é offline, segue o Design System da SPEC 001 e funciona em celulares e tablets.
As contas são a base para as movimentações da SPEC 004. Por isso, esta SPEC cria também
o registro único de lançamentos (ledger), usado pelas transferências e reutilizado pelas
próximas SPECs.

---

## Escopo e Fora de Escopo

### Dentro do escopo

1. Cadastro de contas em quantidade ilimitada.
2. Tipos de conta com evolução sem perda de dados.
3. Listagem, consulta, edição, arquivamento e reativação.
4. Pesquisa, filtros e ordenação.
5. Saldo inicial, atual e composição do saldo.
6. Transferências entre contas, com registro único e lançamentos vinculados.
7. Histórico de lançamentos por conta, com filtros e detalhes.
8. Arquivamento que preserva histórico e lançamentos.
9. Migração do Room de 1 para 2 sem perda de dados.
10. Telas conforme o Design System, responsivas e acessíveis.

### Fora do escopo

- Receitas e despesas comuns (SPEC 004).
- Categorias, subcategorias, parcelamentos e recorrências (SPECs 003 e 004).
- Cartões de crédito e faturas (SPEC 005).
- Orçamentos, metas, dívidas, patrimônio e reserva (SPECs 006 a 010).
- Edição, cancelamento ou estorno de transferência. Nesta SPEC a transferência é criada e
  consultada. Alterações posteriores ficam com a SPEC de movimentações.
- Exclusão definitiva de conta.
- Multimoedas. Nesta SPEC todos os valores são em Real brasileiro (BRL).
- Importação de extratos bancários e conciliação automática (fora do escopo — controle manual), relatórios e notificações.
- Segurança e backup (SPEC 015).

---

## Clarifications

### Session 2026-12-25

- Q: Como o saldo atual da conta deve ser mantido? → A: Calculado: saldo inicial mais a
  soma dos lançamentos. Sem coluna de saldo.
- Q: Como registrar uma transferência entre duas contas? → A: Um registro de
  transferência e dois lançamentos vinculados: saída na origem e entrada no destino.
- Q: Qual é o escopo das transferências nesta SPEC? → A: Criar e consultar na SPEC 002.
  Editar, cancelar e estornar ficam para a SPEC 004.
- Q: Quando o arquivamento de uma conta deve ser bloqueado? → A: Permitir com qualquer
  saldo nesta SPEC. Bloquear com movimentação pendente ou prevista a partir da SPEC 004.
- Q: O saldo negativo deve ser permitido? → A: Permitido, com destaque visual.
- Q: O que fazer com nome duplicado? → A: Avisar e permitir salvar.
- Q: A data de referência pode ser futura? → A: Não. Data futura é bloqueada.

---

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Cadastrar conta (Priority: P1)

O usuário abre Contas, toca em Nova conta, informa nome, tipo, saldo inicial, data de
referência e, opcionalmente, instituição, cor, ícone e descrição. Salva e vê a conta na
lista com o saldo inicial.

**Why this priority**: Sem cadastro não há conta, saldo nem histórico.

**Independent Test**: Criar uma conta com os campos obrigatórios e conferir a lista e o
total.

**Acceptance Scenarios**:

1. **Given** a lista de contas aberta, **When** o usuário salva uma conta válida, **Then**
   a conta aparece na lista com o saldo inicial.
2. **Given** o formulário com nome vazio, **When** o usuário tenta salvar, **Then** vê o
   erro no campo e nada é gravado.
3. **Given** o formulário com valor `123,45`, **When** o usuário salva, **Then** o valor
   é armazenado como 12345 centavos e mostrado como `R$ 123,45`.
4. **Given** o formulário alterado, **When** o usuário cancela, **Then** vê a confirmação
   de descarte e a conta não é gravada.

---

### User Story 2 - Consultar contas e saldos (Priority: P1)

O usuário vê a lista de contas ativas, o saldo de cada uma e o total das contas. Ao tocar
em uma conta, vê os detalhes: dados, saldo e composição do saldo.

**Why this priority**: É a função principal do módulo: enxergar a situação das contas.

**Independent Test**: Abrir a lista, conferir o total e abrir o detalhe de uma conta.

**Acceptance Scenarios**:

1. **Given** duas contas ativas com saldos 100,00 e 50,00, **When** a lista abre, **Then**
   o total mostra `R$ 150,00`.
2. **Given** uma conta arquivada, **When** a lista abre no filtro padrão, **Then** a conta
   não aparece e não entra no total.
3. **Given** o detalhe da conta, **When** o usuário observa o saldo, **Then** vê saldo
   inicial, entradas, saídas, transferências recebidas, transferências enviadas e saldo
   atual.

---

### User Story 3 - Editar conta (Priority: P2)

O usuário altera nome, tipo, instituição, saldo inicial, data de referência, cor, ícone ou
descrição. O histórico é preservado.

**Why this priority**: Erros de digitação e mudanças de dados são frequentes.

**Independent Test**: Editar o nome e o saldo inicial e conferir o novo saldo e o mesmo
histórico.

**Acceptance Scenarios**:

1. **Given** uma conta com lançamentos, **When** o usuário altera o saldo inicial, **Then**
   o saldo atual muda pelo mesmo valor e os lançamentos continuam iguais.
2. **Given** uma conta arquivada, **When** o usuário tenta editar, **Then** a edição é
   bloqueada com a orientação para reativar.

---

### User Story 4 - Arquivar e reativar conta (Priority: P2)

O usuário arquiva uma conta que não usa mais. A conta sai da lista principal, mas o
histórico continua disponível. O usuário pode reativar a conta.

**Why this priority**: A Constituição IV e o Documento Mestre 5.2 exigem preservar o
histórico.

**Independent Test**: Arquivar uma conta com lançamentos, ver o histórico e reativar.

**Acceptance Scenarios**:

1. **Given** uma conta ativa, **When** o usuário confirma o arquivamento, **Then** a conta
   sai da lista padrão, o total muda e o histórico permanece.
2. **Given** uma conta arquivada, **When** o usuário a reativa, **Then** ela volta à lista
   ativa com o mesmo histórico e saldo.
3. **Given** uma conta arquivada, **When** o usuário tenta usá-la como origem ou destino
   de transferência, **Then** o sistema impede e orienta a reativar.

---

### User Story 5 - Pesquisar, filtrar e ordenar (Priority: P3)

O usuário pesquisa pelo nome ou instituição, filtra por status e tipo e escolhe a
ordenação.

**Why this priority**: Com muitas contas, encontrar uma conta precisa ser rápido.

**Independent Test**: Criar três contas, pesquisar uma e alternar a ordenação.

**Acceptance Scenarios**:

1. **Given** contas "Nubank" e "Banco do Brasil", **When** o usuário digita "nu", **Then**
   a lista mostra somente a conta Nubank.
2. **Given** contas ativas e arquivadas, **When** o usuário escolhe o filtro Arquivadas,
   **Then** só as arquivadas aparecem.
3. **Given** duas contas com saldos diferentes, **When** o usuário ordena por saldo
   decrescente, **Then** a de maior saldo vem primeiro.

---

### User Story 6 - Transferir entre contas (Priority: P2)

O usuário cria uma transferência de uma conta para outra. Os saldos são atualizados e a
transferência aparece no histórico das duas contas. O resultado não entra como receita ou
despesa.

**Why this priority**: O Documento Mestre (5.3) inclui transferências na SPEC 002.

**Independent Test**: Transferir 30,00 entre duas contas e conferir os dois saldos e os
dois históricos.

**Acceptance Scenarios**:

1. **Given** contas A e B, **When** o usuário transfere 30,00 de A para B, **Then** A
   perde 30,00, B ganha 30,00 e existe uma única transferência vinculada às duas.
2. **Given** a mesma conta como origem e destino, **When** o usuário tenta transferir,
   **Then** o sistema impede.
3. **Given** uma falha no meio da gravação, **When** a operação falha, **Then** nenhum
   lançamento é gravado.
4. **Given** a transferência gravada, **When** o usuário abre o histórico das duas contas,
   **Then** vê a saída em uma e a entrada na outra.

---

### User Story 7 - Consultar histórico da conta (Priority: P3)

O usuário abre o histórico de uma conta, filtra por período e tipo, ordena por data e abre
os detalhes de um lançamento.

**Why this priority**: O histórico dá sentido ao saldo e será complementado pelas
movimentações da SPEC 004.

**Independent Test**: Com uma transferência, filtrar o histórico e abrir o detalhe.

**Acceptance Scenarios**:

1. **Given** uma conta com lançamentos, **When** o usuário abre o histórico, **Then** vê
   os lançamentos do mais recente para o mais antigo.
2. **Given** o filtro de período, **When** o usuário escolhe um mês, **Then** só aparecem
   lançamentos daquele período.
3. **Given** um lançamento de transferência, **When** o usuário abre o detalhe, **Then** vê
   tipo, valor, data, descrição e a conta relacionada.

---

### Edge Cases

- Conta sem lançamentos: saldo atual igual ao saldo inicial.
- Saldo inicial negativo: permitido, com aviso visual.
- Transferência de valor zero ou negativo: bloqueada.
- Transferência para a mesma conta: bloqueada.
- Transferência com conta arquivada: bloqueada.
- Duplicidade no toque duplo em Salvar: apenas uma conta ou transferência é criada.
- Nome com acento ou caixa diferente na pesquisa: encontrado.
- Conta arquivada com saldo diferente de zero: histórico e saldo preservados.
- Conta com lançamentos: exclusão definitiva não é permitida.
- Migração de 1 para 2 com dados existentes: nenhum registro perdido.
- Falha de disco ao gravar transferência: nada é gravado e o erro é mostrado.
- Fonte ampliada e tela estreita: textos e botões continuam visíveis (rolagem).
- Tema claro e escuro: cores e contraste preservados.

---

## Requirements *(mandatory)*

### Requisitos Funcionais

- **FR-001**: O aplicativo MUST permitir cadastrar contas em quantidade ilimitada, sem
  limite fixo.
- **FR-002**: O cadastro MUST ter nome, tipo, saldo inicial e data de referência
  obrigatórios.
- **FR-003**: Nome MUST ter de 1 a 80 caracteres após remover espaços das pontas.
- **FR-004**: O tipo MUST ser um dos tipos suportados: conta corrente, conta poupança,
  carteira/dinheiro em espécie, conta de pagamento digital, conta de investimento ou
  outra conta.
- **FR-005**: Instituição financeira MUST ser opcional, com até 80 caracteres.
- **FR-006**: Descrição MUST ser opcional, com até 500 caracteres.
- **FR-007**: Cor e ícone MUST ter valores padrão e poder ser escolhidos pelo usuário.
- **FR-008**: A data de criação MUST ser registrada automaticamente.
- **FR-009**: O saldo inicial MUST ser armazenado em centavos, com representação inteira,
  sem ponto flutuante.
- **FR-010**: A data de referência MUST ser uma data válida e não futura.
- **FR-011**: A lista MUST mostrar contas ativas por padrão, com nome, instituição, tipo,
  saldo atual, cor e ícone.
- **FR-012**: A lista MUST mostrar o total dos saldos das contas exibidas.
- **FR-013**: O detalhe da conta MUST mostrar dados, saldo inicial, entradas, saídas,
  transferências recebidas, transferências enviadas e saldo atual.
- **FR-014**: A edição MUST permitir alterar nome, tipo, instituição, saldo inicial, data
  de referência, cor, ícone e descrição, sem perder lançamentos.
- **FR-015**: O arquivamento MUST exigir confirmação e MUST preservar a conta, o saldo e
  os lançamentos.
- **FR-016**: Contas arquivadas MUST ficar fora da lista padrão e do total padrão.
- **FR-017**: O filtro de status MUST permitir ver contas arquivadas.
- **FR-018**: A reativação MUST devolver a conta à lista ativa com o mesmo histórico.
- **FR-019**: Conta arquivada MUST ser somente leitura: não pode ser editada, nem ser
  origem ou destino de transferência.
- **FR-019a**: O arquivamento MUST ser permitido com qualquer saldo nesta SPEC. O
  bloqueio por movimentação pendente ou prevista MUST valer a partir da SPEC 004, quando
  esse estado existir.
- **FR-020**: A pesquisa MUST buscar por nome e instituição, sem diferenciar maiúsculas e
  acentos.
- **FR-021**: Os filtros MUST permitir status e tipo.
- **FR-022**: A ordenação MUST permitir nome, saldo e data de criação, em ordem crescente e
  decrescente.
- **FR-023**: O saldo atual MUST ser calculado a partir do saldo inicial mais a soma dos
  lançamentos da conta. O banco MUST NOT manter coluna de saldo atual.
- **FR-024**: Saldo negativo MUST ser permitido e MUST receber destaque visual.
- **FR-025**: O usuário MUST poder criar transferência com conta de origem, conta de
  destino, valor, data e descrição opcional.
- **FR-026**: A transferência MUST ser gravada em uma única transação de banco, com um
  registro de transferência e dois lançamentos vinculados.
- **FR-027**: A transferência MUST NOT ser contabilizada como receita ou despesa.
- **FR-028**: O sistema MUST impedir transferência com a mesma conta na origem e no
  destino.
- **FR-029**: O sistema MUST impedir transferência com valor menor ou igual a zero.
- **FR-030**: O sistema MUST impedir transferência com conta arquivada.
- **FR-031**: O sistema MUST impedir transferência duplicada por toque duplo ou nova
  tentativa, usando um identificador de solicitação único.
- **FR-032**: A transferência MUST aparecer no histórico das duas contas, como saída na
  origem e entrada no destino.
- **FR-033**: O histórico da conta MUST listar os lançamentos por data decrescente, com
  tipo, valor, data e descrição.
- **FR-034**: O histórico MUST permitir filtro por período e por tipo.
- **FR-035**: O lançamento MUST ter tela ou diálogo de detalhes.
- **FR-036**: O histórico MUST usar a mesma tabela de lançamentos das próximas SPECs, sem
  segunda fonte de verdade.
- **FR-037**: O módulo MUST funcionar sem internet.
- **FR-038**: As telas MUST usar somente tokens e componentes do Design System.
- **FR-039**: O módulo MUST ser responsivo em celular e tablet, retrato e paisagem.
- **FR-040**: As telas MUST ter estados de carregamento, vazio, erro, sucesso e
  confirmação. Cada tela MUST tratar esses estados.
- **FR-041**: A migração do Room de 1 para 2 MUST preservar os dados de `AppMetadata`.
- **FR-042**: A interface MUST ser acessível: rótulos, alvos de 48 dp, contraste e fonte
  ampliada.
- **FR-043**: Os valores MUST ser exibidos em Real brasileiro (BRL).
- **FR-044**: O sistema MUST avisar quando já existir conta ativa com o mesmo nome e
  instituição, mas MUST permitir salvar.

### Requisitos Não Funcionais

- **NFR-001**: A lista de contas MUST abrir em até 1 segundo com 1.000 contas.
- **NFR-002**: A consulta de saldo MUST responder em até 200 ms com 100.000 lançamentos.
- **NFR-003**: Operações de banco MUST rodar fora da thread principal.
- **NFR-004**: A navegação MUST manter 60 quadros por segundo em aparelho físico.
- **NFR-005**: O módulo MUST funcionar offline.
- **NFR-006**: Nenhum dado de conta ou valor MUST aparecer em logs.
- **NFR-007**: O código MUST passar no Android Lint sem erro.
- **NFR-008**: O domínio MUST NOT depender de Android, Room ou Compose.
- **NFR-009**: A arquitetura MUST seguir os módulos aprovados na SPEC 001.

### Key Entities

- **Account**: conta financeira. Campos: `id`, `name`, `type`, `institution`,
  `initialBalanceCents`, `initialBalanceDate`, `colorArgb`, `iconKey`, `description`,
  `status`, `createdAt`, `archivedAt`.
- **AccountType**: conta corrente, conta poupança, carteira/dinheiro em espécie, conta de
  pagamento digital, conta de investimento, outra. Armazenado como código estável em
  texto, para permitir novos tipos.
- **AccountStatus**: ativa ou arquivada.
- **LedgerEntry**: lançamento único. Campos: `id`, `accountId`, `kind`, `amountCents`
  (com sinal), `date`, `description`, `transferId` (opcional), `createdAt`.
- **LedgerEntryKind**: entrada, saída, transferência recebida, transferência enviada.
- **Transfer**: operação única entre duas contas. Campos: `id`, `fromAccountId`,
  `toAccountId`, `amountCents`, `date`, `description`, `createdAt`, `requestId` (único).
- **AccountBalance**: saldo inicial, entradas, saídas, transferências recebidas,
  transferências enviadas e saldo atual.
- **AppMetadata**: mantida da SPEC 001.

As entidades de receitas, despesas e categorias ficam para as SPECs 003 e 004.

---

## Restrições Arquiteturais

- **RA-001**: Manter os módulos da SPEC 001: `app`, `core:ui`, `core:domain`,
  `core:data`.
- **RA-002**: Criar o módulo `feature:accounts` para telas e ViewModels de contas.
- **RA-003**: O domínio MUST conter modelos, regras de saldo e interfaces de repositório.
- **RA-004**: A camada de dados MUST implementar Room e repositórios.
- **RA-005**: As telas MUST usar apenas componentes de `core:ui`.
- **RA-006**: O Room MUST subir para a versão 2 com migração explícita e esquema
  exportado.
- **RA-007**: O saldo atual MUST ser calculado, não mantido como coluna editável.
- **RA-008**: A transferência MUST ser gravada em transação única.
- **RA-009**: Nenhuma nova dependência sem justificativa e aprovação.
- **RA-010**: Valores monetários MUST usar `Long` em centavos.

---

## Critérios de Aceite

- **AC-001**: É possível cadastrar 100 contas sem limite fixo.
- **AC-002**: Conta com nome vazio não é gravada e mostra erro.
- **AC-003**: Valor `123,45` é armazenado como `12345` centavos.
- **AC-004**: Conta cadastrada aparece na lista com o saldo inicial.
- **AC-005**: Total da lista soma apenas as contas exibidas.
- **AC-006**: Conta arquivada não aparece na lista padrão nem no total.
- **AC-007**: Filtro de status mostra contas arquivadas.
- **AC-008**: Arquivar conta preserva histórico e saldo.
- **AC-009**: Reativar conta devolve a conta à lista com o mesmo histórico.
- **AC-010**: Conta arquivada não pode ser editada nem transferir.
- **AC-011**: Editar saldo inicial altera o saldo atual e mantém os lançamentos.
- **AC-012**: Saldo atual é igual ao saldo inicial mais a soma dos lançamentos.
- **AC-013**: Transferência debita a origem, credita o destino e grava uma única operação.
- **AC-014**: Transferência não altera receitas nem despesas.
- **AC-015**: Transferência para a mesma conta é bloqueada.
- **AC-016**: Transferência com valor zero ou negativo é bloqueada.
- **AC-017**: Toque duplo em Salvar cria apenas um registro.
- **AC-018**: Transferência aparece no histórico das duas contas.
- **AC-019**: Histórico ordena por data decrescente.
- **AC-020**: Filtro de período e tipo funciona no histórico.
- **AC-021**: Detalhe do lançamento mostra os dados da transferência.
- **AC-022**: Pesquisa ignora maiúsculas e acentos.
- **AC-023**: Ordenação por nome, saldo e data funciona nas duas direções.
- **AC-024**: Migração 1 para 2 preserva `AppMetadata`.
- **AC-025**: O módulo funciona em modo avião.
- **AC-026**: Telas usam apenas tokens e componentes do Design System.
- **AC-027**: Telas funcionam em celular e tablet, nos temas claro e escuro.
- **AC-028**: Telas passam em rótulos, alvos de 48 dp e fonte ampliada.
- **AC-029**: Nenhum valor ou dado de conta aparece em logs.
- **AC-030**: Conta com nome e instituição repetidos mostra aviso e permite salvar.
- **AC-031**: Data de referência futura é bloqueada com erro.

---

## Cenários de Teste

- **CT-001**: Cadastro válido e inválido de conta.
- **CT-002**: Cadastro de 100 contas.
- **CT-003**: Formatação e armazenamento de valores monetários.
- **CT-004**: Cálculo de saldo sem lançamentos.
- **CT-005**: Cálculo de saldo com entradas, saídas e transferências.
- **CT-006**: Edição de saldo inicial com lançamentos existentes.
- **CT-007**: Arquivamento e reativação.
- **CT-008**: Conta arquivada bloqueia edição e transferência.
- **CT-009**: Transferência válida entre contas.
- **CT-010**: Transferência para a mesma conta.
- **CT-011**: Transferência com valor inválido.
- **CT-012**: Transferência duplicada por toque duplo.
- **CT-013**: Falha no meio da transferência não deixa lançamento parcial.
- **CT-014**: Histórico por conta e filtros.
- **CT-015**: Pesquisa sem diferenciar caixa e acentos.
- **CT-016**: Filtros e ordenação da lista.
- **CT-017**: Migração 1 para 2 com dados preservados.
- **CT-018**: Persistência offline e reabertura do app.
- **CT-019**: Responsividade em celular e tablet.
- **CT-020**: Temas claro e escuro.
- **CT-021**: Acessibilidade: rótulos, 48 dp e fonte ampliada.
- **CT-022**: Logs sem dados sensíveis.

---

## Dependências e Riscos

### Dependências

- Constituição v1.1.0, Documento Mestre v1.1.0 e Design System.
- SPEC 001 implementada (Room v1, tema, componentes, navegação).
- SPEC 004 reutilizará a tabela de lançamentos criada aqui.
- Autorização explícita do usuário para implementar.

### Riscos

- **R-001**: Cálculo de saldo com muitos lançamentos pode ficar lento sem índices.
- **R-002**: Migração 1 para 2 mal testada pode perder dados.
- **R-003**: Transferência sem transação única pode gerar saldo inconsistente.
- **R-004**: Duplicidade de lançamentos por toque duplo.
- **R-005**: Tipos de conta fixos no banco podem dificultar evolução.
- **R-006**: A regra de bloqueio por movimentação pendente só pode ser testada a partir
  da SPEC 004.
- **R-007**: Escopo de transferências pode invadir a SPEC 004.

---

## Estratégia de Implementação

1. Obter autorização explícita para implementar.
2. Criar o módulo `feature:accounts` e a injeção de dependências.
3. Criar modelos e regras de saldo no domínio.
4. Criar entidades, DAOs, índices e migração 1 para 2 no Room.
5. Criar repositórios de contas, transferências e lançamentos.
6. Criar telas de lista, detalhe, formulário e transferência.
7. Criar histórico e detalhes do lançamento.
8. Adicionar testes unitários, de banco e de interface.
9. Validar Design System, acessibilidade, responsividade e offline.

A implementação começa após aprovação desta SPEC, do plano e das decisões.

---

## Success Criteria *(mandatory)*

- **SC-001**: O usuário cadastra uma conta em menos de 30 segundos.
- **SC-002**: 100% dos saldos exibidos batem com o saldo inicial mais os lançamentos.
- **SC-003**: 100% das transferências geram exatamente dois lançamentos vinculados.
- **SC-004**: Nenhuma migração perde dados em teste.
- **SC-005**: O módulo abre e opera sem internet.
- **SC-006**: 100% das telas usam apenas o Design System.
- **SC-007**: 100% dos critérios de acessibilidade passam em teste.
- **SC-008**: Nenhum valor de conta aparece em logs.

---

## Assumptions

- Moeda única: Real brasileiro (BRL).
- Valores em centavos com `Long`.
- Contas não são excluídas; apenas arquivadas.
- Transferências são imediatas, sem status pendente nesta SPEC.
- Saldo atual é calculado; não existe coluna de saldo.
- Arquivamento é permitido com qualquer saldo nesta SPEC. O bloqueio por pendência vale
  a partir da SPEC 004.
- Lançamentos de receita e despesa serão adicionados pela SPEC 004 na mesma tabela.
- O app continua offline.
- O Design System da SPEC 001 é obrigatório.

---

## Decisões

| ID | Decisão | Resultado | Data |
|---|---|---|---|
| D-006 | Saldo atual | Calculado: saldo inicial mais a soma dos lançamentos | 2026-12-25 |
| D-007 | Saldo negativo | Permitido, com destaque visual | 2026-12-25 |
| D-008 | Arquivar com pendências | Permitir com qualquer saldo nesta SPEC; bloquear com pendência a partir da SPEC 004 | 2026-12-25 |
| D-009 | Modelo da transferência | Um registro `Transfer` e dois lançamentos | 2026-12-25 |
| D-012 | Escopo das transferências | Criar e consultar na SPEC 002; editar e estornar na SPEC 004 | 2026-12-25 |
| D-010 | Nome duplicado | Avisar e permitir salvar | 2026-12-25 |
| D-011 | Data de referência futura | Bloquear | 2026-12-25 |

Todas as decisões estão aprovadas. A implementação depende da autorização explícita do
usuário.
