# Validação — Fundação (SPEC 001)

Atualizado em 2026-12-25. Ambiente: emulador `diecast_test` (API 36, renderização por
software), JDK 17.

## Build

| Item | Comando | Resultado |
|---|---|---|
| Debug | `./gradlew :app:assembleDebug` | PASSOU |
| Release | `./gradlew :app:assembleRelease` | PASSOU (APK assinado) |
| Testes unitários | `./gradlew test` | 6 de 6 passaram |
| Lint | `./gradlew lintDebug` | 0 erros, 52 avisos |
| Testes de interface | `./gradlew :app:connectedDebugAndroidTest` | 14 de 14 passaram |
| Testes de banco | `./gradlew :core:data:connectedDebugAndroidTest` | 4 de 4 passaram |

Avisos do Lint: 45 `GradleDependency`, 6 `AndroidGradlePluginVersion` e 1
`DataExtractionRules`. Nenhum aviso de código.

## Desempenho

| Item | Comando | Meta | Resultado |
|---|---|---|---|
| Abertura fria | `adb shell am start -W br.com.minhasfinancas` | até 2 s | 2,66 s; 3,18 s; 3,44 s (debug no emulador) |
| Quadros | `dumpsys gfxinfo` durante 20 trocas de destino | 60 fps | 290 quadros; 229 com atraso (79%); 50º percentil 57 ms; 90º 105 ms |
| Volume | `VolumeTest` | 10.000 registros | PASSOU |

A meta de 60 fps **não foi atingida** no emulador com renderização por software. A
navegação usa transição de fade de 150 ms. O resultado precisa ser confirmado em aparelho
físico, porque o emulador não tem aceleração de GPU.

A meta de abertura fria também não foi atingida no emulador com build de debug.

## Acessibilidade

| Item | Método | Resultado |
|---|---|---|
| Fonte ampliada (2x) | `FontScaleTest` | PASSOU |
| Rótulos dos destinos | `AccessibilityTest` | PASSOU |
| Alvo de toque de 48 dp | `DesignSystemConsistencyTest` | PASSOU |

## Offline e privacidade

| Item | Método | Resultado |
|---|---|---|
| Modo avião | `adb shell cmd connectivity airplane-mode enable` | PASSOU (`Status: ok`) |
| Logs sem dados financeiros | `adb logcat` após abrir o app | PASSOU (só mensagens do sistema) |

## Pendências

- Medir abertura fria e quadros no release, em aparelho físico com GPU.
- Guardar o keystore e a senha em local seguro; sem eles não é possível atualizar o APK.

---

## SPEC 002 — Módulo de Contas (2026-12-25)

| Item | Resultado |
|---|---|
| Build debug e release | PASSOU (APK 1,7 MB, assinado) |
| Testes unitários | 40 de 40 passaram |
| Testes de banco e migração | 13 de 13 passaram |
| Testes de interface do módulo | 22 de 22 passaram |
| Testes de integração do app | 15 de 15 passaram |
| Lint | 0 erros, 55 avisos |

### Migração do Room

- Versão 1 para 2 com `MIGRATION_1_2`. Preserva `app_metadata`.
- `Migration1To2Test` valida o esquema exportado da versão 2.
- Sem `fallbackToDestructiveMigration`.

### Desempenho

Medido no emulador com renderização por software:

- 1.000 contas e 100.000 lançamentos.
- Lista com saldos: 44 ms.
- Consulta de saldo de uma conta: 3 ms.
- Inserção dos 100.000 lançamentos: 12,3 s (só no teste de carga).

As metas NFR-001 (1 s) e NFR-002 (200 ms) foram atingidas na consulta.

### Offline e privacidade

- O app não pede permissão de internet (`OfflineTest`).
- Nenhuma dependência de rede foi adicionada.

### Decisões de implementação

- Adicionada a biblioteca `androidx.hilt:hilt-navigation-compose:1.2.0`, necessária para
  ViewModels com Hilt em Compose. Nenhuma outra dependência nova.
- A rota `contas` passou a abrir o módulo novo. Quatro testes da SPEC 001 tiveram o texto
  esperado atualizado para "Nova conta".
- `MainNavigationTest` e `StateRestorationTest` passaram a usar `MainActivity` para ter
  Hilt disponível.

### Pendências

- Medir 60 fps das telas novas em aparelho físico.
- Revisão visual das telas novas em aparelho físico.
- Editar, cancelar e estornar transferência ficam para a SPEC 004.


---

## Revisão visual — SPEC 002 (2026-12-25)

Inspecionadas no emulador `hotwheels_test` (API 36, 1080x2400, renderização por
software): lista de contas e cadastro de conta. Detalhe, histórico e transferência
não foram capturados por limitação da automação de navegação; revisados por
leitura de código.

### Evidências

- Lista de contas: cabeçalho "Contas", cartão "Total das contas R$ 0,00", campo
  de pesquisa, filtros (Todas/Ativas/Arquivadas), filtros Tipo e ordenação, estado
  vazio "Nenhuma conta", FAB "Nova conta", barra inferior com 5 destinos.
- Cadastro: cabeçalho "Nova conta" com voltar, campos Nome, Instituição, Tipo,
  Saldo inicial, Data de referência, Descrição, seletor de cor (6 círculos) e
  ícone (6 ícones), botão "Salvar". Estado de foco com borda destacada no campo
  de saldo.

### Problemas encontrados

- Anel de seleção de cor usava valor fixo de 3 dp, fora dos tokens do Design System.

### Correções realizadas

- `AccountFormScreen.kt`: anel de seleção de cor passou a usar `Dimens.SpaceXs`
  (4 dp). Testes unitários do módulo `feature:accounts` reexecutados: todos
  passaram.

### Pendências que dependem de aparelho físico

- Captura e revisão das telas de detalhe, histórico e transferência.
- Tema escuro (não validado em aparelho).
- Responsividade em tablet (não validada).
- Medição de 60 fps nas telas novas.


---

## SPEC 003 — Categorias (implementação parcial)

Implementado: domínio, persistência (Room v3, migração 2→3), repositório, módulo
feature:categories (lista com pesquisa/filtros/ordenação, formulário com tipo e
subcategoria, arquivar/reativar), navegação, seed de categorias padrão.

Testes:
- Unitários de `feature:categories`: passaram.
- Instrumentados: `CategoryDaoTest`, `Migration2To3Test` criados (execução depende de
  emulador/dispositivo).

Pendências: revisão visual, validação em aparelho físico, testes de acessibilidade e
responsividade.

---

## SPEC 006 — Orçamentos (2026-12-26)

| Item | Comando | Resultado |
|---|---|---|
| Testes unitários de domínio | `./gradlew :core:domain:test` | 33 de 33 passaram (8 de `BudgetCalculatorTest`, 3 de `CreateBudgetTest`) |
| Compilação do app | `./gradlew :app:compileDebugKotlin` | PASSOU |
| Compilação dos testes de banco | `./gradlew :core:data:compileDebugAndroidTestKotlin` | PASSOU |
| Testes de banco e migração | `./gradlew :core:data:connectedDebugAndroidTest` (filtro `BudgetDaoTest`, `Migration5To6Test`) | 6 de 6 passaram no emulador `diecast_test` (API 36) |

### Testes criados nesta tarefa

- `CreateBudgetTest`: cobre `CreateBudget`, `UpdateBudget` e `ArchiveBudget` com repositório falso.
- `Migration5To6Test`: valida a criação de `budgets` e `budget_category_limits` na migração 5→6.
- `BudgetDaoTest`: cobre inserção, consulta por status, substituição de limites por categoria e arquivamento.

### Correções realizadas

- `BudgetEntity` ganhou o índice `index_budgets_status` (já previsto em `MIGRATION_5_6`). Antes,
  o esquema exportado não tinha o índice e a migração falhava na validação. O esquema `6.json` foi atualizado.
- Removidos `PlanejamentoScreen` de `FoundationScreens.kt` e o import sem uso em `AppNavHost.kt`.

### Alertas e validação (2026-12-26)

- T034: `CreateBudget` e `UpdateBudget` validam que todo limite usa categoria existente do tipo `EXPENSE`. O formulário passou a usar esses use cases. Testes novos em `CreateBudgetTest`: 7 de 7 passaram.
- T039, T041 e T042: faixas de alerta (50/75/90/100% e excedido) com rótulo e cor dos tokens do Material 3 na lista e no detalhe. A informação não depende só de cor. O leitor de tela descreve o percentual e a faixa.
- Build debug: `./gradlew :app:assembleDebug` passou.

### Validação no emulador — T048 e T051 (2026-12-26)

Emulador `diecast_test` (API 36, 1080x2340, 440 dpi), APK debug, dados injetados no
banco para simular despesas e compra de cartão. Capturas em `/tmp/spec006-*.png`.

#### Quickstart (T051)

| Cenário | Resultado |
|---|---|
| 1. Criar orçamento mensal | PASSOU: form → lista mostra "Orcamento", "Mensal", "Limite: R$ 1.000,00", faixa "Dentro do planejado" |
| 2. Acompanhar execução | PASSOU: Planejado R$ 1.000,00, Gasto R$ 200,00, Restante R$ 800,00, 20,0% e categoria com 20% |
| 3. Alertas visuais | PASSOU: faixas 50% (Atenção), 75% (Atenção), 90% (Crítico) e 100% (Limite excedido) no total e por categoria |
| 4. Cartão (anti-duplicidade) | PASSOU: parcela de R$ 100,00 somada uma vez; `CARD_PAYMENT` de R$ 100,00 ignorado (total R$ 200,00) |
| 5. Duplicar orçamento | PASSOU: novo orçamento no mês seguinte com mesmo nome, tipo e limite por categoria |
| 6. Histórico | **FALHOU em parte**: arquivar remove o orçamento da lista ativa e a categoria arquivada continua exibida no detalhe (RF-07 ok). Não existe tela nem filtro "Histórico" para ver orçamentos arquivados no Planejamento. O comparativo mostra os dois orçamentos |
| 7. Migração v5 → v6 | Coberto por `Migration5To6Test` (passou). Não havia APK v5 para atualizar no emulador |

#### Design System, temas, responsividade e TalkBack (T048)

| Item | Método | Resultado |
|---|---|---|
| Tema escuro | capturas da lista e do detalhe | PASSOU: rótulos e barras nas cores da faixa |
| Tema claro | `cmd uimode night no` | PASSOU: contraste e cores ok |
| Fonte 2x | `settings put system font_scale 2.0` | PASSOU após correção (ver abaixo) |
| Tablet | `wm size 1600x2560`, `wm density 320` (800x1280 dp) | PASSOU: trilho lateral, conteúdo abaixo de 840 dp |
| TalkBack | dump de acessibilidade (`content-desc`) | PASSou nos rótulos e barras: percentual e faixa são descritos. O áudio do TalkBack não foi ouvido |

#### Defeitos corrigidos

- `BudgetDetailScreen`: conteúdo não rolava e a última categoria e os botões ficavam fora da tela com fonte 2x; o nome e o valor da categoria se sobrepunham. Tela passou a rolar e os textos ficaram empilhados.
- `BudgetFormScreen`: chips de período quebravam em várias linhas com fonte 2x. A linha agora rola na horizontal.
- `BudgetsListScreen` e `BudgetDetailScreen`: conteúdo limitado a `Dimens.ContentMaxWidth` (840 dp) e centralizado em telas grandes.

#### Problemas encontrados fora do escopo da SPEC 006 (não corrigidos)

- Barra de navegação inferior: rótulos quebram em várias linhas com fonte 2x ("Painel" → "Pain/Painel") e ficam cortados; no trilho lateral, "Movimentações" sai da borda esquerda.
- `Consumido: 50.0%` usa ponto decimal em vez de vírgula (demais valores usam pt-BR).
- Chips de período mostram os nomes em inglês: `MONTHLY`, `WEEKLY`, `CUSTOM`.
- Telas do módulo usam `Scaffold`, `TopAppBar` e `Button` diretos, não os componentes do Design System (`ScreenScaffold`, `AppTopBar`, `AppButton`), e valores fixos em dp.

### Pendências

- T051: cenário 6 falha porque a tela de Histórico de orçamentos arquivados não existe.
- T048: áudio do TalkBack não foi ouvido; correções acima não testadas em aparelho físico.
- T052: APK debug e release gerados em 2026-12-26. O release está assinado e passou em `apksigner verify`. A instalação em aparelho ou emulador não foi feita.

---

## Capacidade de gasto e projeção financeira — extensão da SPEC 006 (2026-12-26)

Aprovada pelo proprietário com 5 decisões: somente contas ativas; receitas e despesas
previstas (`PENDING`) sem alterar o saldo até a efetivação; cartões pela data de
vencimento da fatura; reserva mensal configurável; limite diário dividido pelos dias
restantes com os centavos no último dia.

### Regras implementadas

- `availableCents = saldo das contas ativas (SETTLED) - reserva mensal - despesas PENDING do mês - faturas em aberto com vencimento no mês`.
- `projectedEndBalanceCents = saldo das contas ativas + receitas PENDING do mês - despesas PENDING do mês - faturas em aberto com vencimento no mês`.
- Fatura em aberto = fatura com status diferente de `PAID`; saldo devedor = parcelas `ACTIVE` - `paidCents`.
- `dailyLimitCents = floor(available / diasRestantes)`; última diária = `available - daily * (dias - 1)`. Se `available <= 0` ou sem dias restantes, limite diário zero.
- Simulação de compra à vista: desconta o valor do disponível, do limite diário e da sobra prevista.

### Alterações realizadas

- Room v7 com `MIGRATION_6_7` e tabela `planning_settings` (`monthlyReserveCents`). Esquema `7.json` gerado.
- `PlanningDao`, `PlanningRepositoryImpl`, `PlanningModule` com consultas agregadas.
- Domínio: `SpendingCapacity`, `PurchaseImpact`, `SpendingCapacityCalculator`, `GetSpendingCapacity`, `GetMonthlyReserve`, `SetMonthlyReserve`, `SettleTransaction`.
- Transações: opção "Lançamento previsto (não altera o saldo)" no formulário; lista mostra "Previsto"; detalhe mostra "Previsto" e botão "Efetivar lançamento"; tela de detalhe passou a rolar.
- Planejamento: cartão "Capacidade de gasto" na lista; tela nova `SpendingCapacityScreen` com projeção, edição da reserva e simulação de compra.

### Testes

| Item | Resultado |
|---|---|
| `:core:domain:test` | 49 de 49 passaram (7 de `SpendingCapacityCalculatorTest`, 5 de `CapacityUseCasesTest`) |
| `:core:data:connectedDebugAndroidTest` (filtro `PlanningDaoTest`, `Migration6To7Test`, `Migration5To6Test`, `BudgetDaoTest`) | 11 de 11 passaram no emulador `diecast_test` |
| `:app:assembleDebug` | PASSOU |
| Validação manual no emulador | PASSOU: app migrou o banco v6 → v7 com dados antigos; lista e tela de capacidade mostraram saldo, reserva, faturas pendentes (R$ 100,00), disponível, diário e sobra. Reserva de R$ 500,00 → disponível R$ 4.900,00, diário R$ 816,66 e último dia R$ 816,70. Simulação de R$ 200,00 → disponível R$ 4.700,00, diário R$ 783,33, sobra R$ 5.200,00. Lançamento previsto de R$ 100,00 reduziu o disponível sem mudar o saldo; ao efetivar, o saldo caiu R$ 100,00 e o disponível ficou igual |

### Pendências

- Simulação cobre compra à vista paga hoje por conta ativa; compra no cartão não é simulada (seguiria o vencimento da fatura).
- Datas de referência usam o dia do aparelho ao abrir a tela; não há atualização automática na virada do dia.
- Reserva mensal é única (não varia por mês) e não gera lançamento financeiro.
- Não há especificação própria (SPEC) para a extensão; ela foi implementada por decisão direta do proprietário.
- APK release não foi gerado de novo.
