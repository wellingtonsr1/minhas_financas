# Especificação: Fundação do Aplicativo Minhas Finanças

**Feature Branch**: `001-fundacao-aplicativo`

**Created**: 2026-12-25

**Status**: Pronta para implementação — aguarda autorização explícita do proprietário

**Input**: "Criar a SPEC 001 — Fundação do aplicativo Minhas Finanças: estrutura Android,
arquitetura, persistência, interface inicial e qualidade."

**Fontes**: Constituição v1.0.0, Documento Mestre v1.0.0, AGENTS.md v1.0.0.

---

## Objetivo e Contexto

O Minhas Finanças é um aplicativo Android de gestão financeira pessoal, offline, com
dados locais e sem cadastro obrigatório (Documento Mestre, seções 1, 4 e 5).

Esta SPEC define a fundação técnica do aplicativo: estrutura de projeto, arquitetura em
camadas, persistência local, tema, navegação principal, componentes compartilhados e
infraestrutura de testes.

A fundação também estabelece o Design System do aplicativo: tokens, paleta, tipografia,
espaçamentos, formas, componentes, cabeçalhos, navegação, estados e feedbacks. Toda
SPEC futura deverá consultar e respeitar esse Design System.

A fundação não implementa funcionalidades financeiras. Ela cria a base estável sobre a
qual as SPECs 002 a 017 serão construídas. O resultado é um aplicativo que compila,
instala, abre no Painel e navega entre os cinco destinos principais, com estados visuais
padronizados e persistência pronta para evoluir.

---

## Escopo e Fora de Escopo

### Dentro do escopo

1. Projeto Android nativo em Kotlin com Jetpack Compose e Material Design 3.
2. Suporte a smartphones e tablets, retrato e paisagem.
3. Temas claro e escuro, com opção de seguir o sistema.
4. Idioma inicial Português do Brasil, com textos em recursos.
5. Arquitetura em camadas: apresentação, domínio e dados.
6. MVVM com estado de interface único por tela.
7. Navegação principal com cinco destinos.
8. Banco Room com versão inicial, exportação de esquema e estratégia de migração.
9. Repositórios com abstrações no domínio e implementação nos dados.
10. Biblioteca de componentes reutilizáveis e identidade visual.
11. Estados de carregamento, vazio e erro padronizados.
12. Acessibilidade básica e responsividade.
13. Infraestrutura de testes unitários, de banco e de interface.
14. Configuração de compilação debug e release.
15. Fundação do Design System: tokens, paleta, tipografia, espaçamentos, formas,
    componentes, cabeçalhos, navegação, estados, feedbacks, responsividade e
    acessibilidade.

### Fora do escopo

- Tabelas definitivas de contas, categorias, movimentações, cartões, faturas,
  parcelamentos, recorrências, orçamentos, metas, dívidas, patrimônio, reserva,
  assinaturas, importação de extratos bancários, conciliação automática, anexos e configurações.
- Regras financeiras, cálculos, saldos e relatórios.
- Autenticação por PIN ou biometria e bloqueio automático (SPEC 015).
- Backup e restauração (SPEC 015).
- Painel com indicadores reais (SPECs posteriores).
- Notificações, importação de extratos bancários e exportação.
- Sincronização, nuvem e serviços externos.

---

## Clarifications

### Session 2026-12-25

- Q: Ao tocar em Voltar a partir de um destino principal (por exemplo, Contas), para onde o app deve ir? → A: Voltar leva ao Painel; um segundo Voltar fecha o app.
- Q: Na fundação, o usuário deve poder escolher o tema manualmente ou apenas seguir o sistema? → A: Seguir só o sistema; a escolha manual fica na SPEC 016.
- Q: Como deve ser a navegação principal em tablets e em telas largas? → A: Trilho lateral em telas médias e expandidas; barra inferior em telas compactas.
- Q: O que o destino "Mais" deve mostrar na fundação? → A: Lista de módulos futuros, desabilitados, como prévia do menu.
- Q: Enquanto a paleta de marca não estiver definida, qual base de cores a fundação deve usar? → A: Paleta base do Material 3, fixa, com cor dinâmica desligada.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Abrir o app e navegar pelos módulos principais (Priority: P1)

O usuário instala o aplicativo, abre e vê o Painel. A barra de navegação principal
permite alternar entre Painel, Movimentações, Contas, Planejamento e Mais. Cada destino
mostra uma tela de fundação com título e estado vazio.

**Why this priority**: Sem navegação e estrutura de tela o aplicativo não existe. É o
MVP da fundação.

**Independent Test**: Instalar o APK de debug, abrir o app e percorrer os cinco destinos
com toques e com o botão Voltar.

**Acceptance Scenarios**:

1. **Given** o app instalado e sem dados, **When** o usuário abre o app, **Then** o
   destino Painel é exibido com título e estado vazio.
2. **Given** o app aberto no Painel, **When** o usuário toca em Contas, **Then** a tela
   de Contas é exibida e o item Contas fica marcado como selecionado.
3. **Given** o app aberto em Contas, **When** o usuário toca no botão Voltar, **Then** o
   app vai para o Painel; um segundo Voltar fecha o app.
4. **Given** o app sem internet, **When** o usuário navega entre os destinos, **Then**
   todas as telas abrem normalmente.

---

### User Story 2 - Usar tema claro e escuro conforme o sistema (Priority: P2)

O usuário alterna o tema do Android entre claro e escuro. O aplicativo acompanha a
mudança sem reiniciar e mantém boa legibilidade.

**Why this priority**: A Constituição (VI) e o Documento Mestre (10.2) exigem os dois
temas. A fundação define os tokens usados por todas as telas futuras.

**Independent Test**: Com o app aberto, trocar o tema do sistema e conferir as cores de
fundo, texto, navegação e componentes.

**Acceptance Scenarios**:

1. **Given** o tema do sistema em claro, **When** o usuário abre o app, **Then** o app
   usa o esquema claro.
2. **Given** o app aberto no tema claro, **When** o usuário muda o sistema para escuro,
   **Then** o app passa ao esquema escuro sem reiniciar.
3. **Given** qualquer tema, **When** o usuário lê textos e ícones, **Then** o contraste
   atende ao mínimo de acessibilidade.

---

### User Story 3 - Usar em tablet e em paisagem (Priority: P2)

O usuário abre o app em um tablet ou gira o celular para paisagem. O layout se adapta e
a navegação continua acessível.

**Why this priority**: A Constituição (VI) e o RNF-006 exigem celulares e tablets.

**Independent Test**: Abrir o app em um tablet e em paisagem, conferir navegação e
conteúdo sem cortes.

**Acceptance Scenarios**:

1. **Given** um tablet, **When** o usuário abre o app, **Then** a navegação aparece como
   trilho lateral e o conteúdo usa a largura disponível.
2. **Given** um celular em retrato, **When** o usuário gira para paisagem, **Then** o
   conteúdo continua visível, sem sobreposição com a navegação.
3. **Given** fonte do sistema ampliada, **When** o usuário abre o app, **Then** os textos
   não são cortados.

---

### User Story 4 - Entender estados de carregamento, vazio e erro (Priority: P3)

O usuário vê mensagens claras quando uma tela carrega, não tem dados ou falha.

**Why this priority**: A Constituição (VI, VII) e o AGENTS.md (11, 17) exigem estados
padronizados e erros compreensíveis.

**Independent Test**: Forçar cada estado em uma tela de fundação e conferir texto, ícone
e ação.

**Acceptance Scenarios**:

1. **Given** uma tela carregando, **When** o usuário observa, **Then** vê um indicador de
   carregamento com descrição acessível.
2. **Given** uma tela sem dados, **When** o usuário observa, **Then** vê um estado vazio
   com explicação e, quando aplicável, uma ação.
3. **Given** uma falha simulada, **When** a tela tenta carregar, **Then** vê um estado de
   erro com mensagem compreensível e opção de tentar novamente.

---

### User Story 5 - Manter a tela atual ao girar ou reabrir (Priority: P3)

O usuário gira o aparelho ou sai do app e volta. O destino atual é preservado.

**Why this priority**: Evita perda de contexto e é base para o estado das próximas telas
(Constituição VIII).

**Independent Test**: Abrir Planejamento, girar o aparelho, sair para a tela inicial e
voltar ao app.

**Acceptance Scenarios**:

1. **Given** o app em Planejamento, **When** o usuário gira o aparelho, **Then** o app
   continua em Planejamento.
2. **Given** o app em Contas, **When** o usuário sai e volta ao app, **Then** o app
   restaura o destino Contas.

---

### Edge Cases

- Sem espaço em disco para criar o banco: o app mostra erro e não trava.
- Banco corrompido na abertura: o app mostra erro de recuperação sem apagar dados.
- Mudança de tema durante uma navegação: o destino atual é mantido.
- Fonte muito grande: textos quebram linha, sem corte.
- Tablet em paisagem com fonte ampliada: navegação e conteúdo continuam utilizáveis.
- Toque duplo rápido em um destino: não cria destinos duplicados na pilha.
- Rotação durante o carregamento: o carregamento não reinicia de forma visível.

---

## Requirements *(mandatory)*

### Requisitos Funcionais

- **FR-001**: O aplicativo MUST ser Android nativo, em Kotlin, com Jetpack Compose e
  Material Design 3 (Constituição II).
- **FR-002**: O aplicativo MUST compilar e executar em debug e em release.
- **FR-003**: O aplicativo MUST exibir o nome "Minhas Finanças" no launcher.
- **FR-004**: Todos os textos de interface MUST estar em recursos de string, com
  Português do Brasil como idioma inicial.
- **FR-005**: O aplicativo MUST oferecer tema claro e escuro e MUST seguir somente o tema
  do sistema nesta SPEC; a escolha manual fica na SPEC 016.
- **FR-006**: O aplicativo MUST usar um conjunto único de design tokens de cor,
  tipografia, forma, espaçamento, borda e elevação, definido em um módulo compartilhado
  de interface.
- **FR-007**: O aplicativo MUST adaptar a navegação ao tamanho da tela: barra inferior
  em telas compactas e trilho lateral em telas médias e expandidas.
- **FR-008**: O aplicativo MUST oferecer os destinos Painel, Movimentações, Contas,
  Planejamento e Mais (Documento Mestre 10.3).
- **FR-009**: Cada destino MUST exibir título próprio e um estado vazio de fundação. O
  destino Mais MUST exibir uma lista de módulos futuros desabilitados, como Configurações
  e Segurança e backup (Documento Mestre 5.23 e 5.24).
- **FR-010**: A navegação MUST preservar o destino atual em mudança de configuração e
  em recriação do processo.
- **FR-011**: O botão Voltar MUST levar ao Painel a partir de qualquer destino principal;
  um segundo Voltar MUST fechar o app.
- **FR-012**: O código MUST separar apresentação, domínio e dados, sem regras de negócio
  nas telas (Constituição II, Documento Mestre 7.6).
- **FR-013**: Cada tela MUST expor um estado de interface único com, no mínimo, os
  estados Carregando, Conteúdo, Vazio e Erro.
- **FR-014**: O aplicativo MUST ter um tratamento padronizado de erros, com mensagem
  compreensível ao usuário e registro técnico sem dados financeiros sensíveis
  (AGENTS.md 17).
- **FR-015**: O aplicativo MUST usar Hilt para injeção de dependências, aprovado em
  2026-12-25 (D-001).
- **FR-016**: O aplicativo MUST criar um banco Room local com versão inicial 1.
- **FR-017**: O banco MUST exportar o esquema para controle de versão.
- **FR-018**: O banco MUST usar migrações explícitas e MUST NOT usar migração destrutiva
  em release (Constituição IV, AGENTS.md 9).
- **FR-019**: O domínio MUST expor abstrações de repositório, implementadas na camada de
  dados.
- **FR-020**: O aplicativo MUST funcionar sem internet e MUST NOT declarar permissão de
  rede para as funções de fundação.
- **FR-021**: O aplicativo MUST oferecer um conjunto inicial de componentes base:
  estrutura de tela, barra superior, botões, cartões, campos, diálogos e estados.
- **FR-022**: Os componentes interativos MUST ter rótulo acessível, área de toque mínima
  de 48 dp e informação que não dependa só de cor (Constituição VII).
- **FR-023**: O aplicativo MUST suportar ampliação de fonte do Android sem corte de
  texto.
- **FR-024**: O aplicativo MUST incluir testes unitários da camada de domínio e dos
  ViewModels de fundação.
- **FR-025**: O aplicativo MUST incluir testes de interface da navegação principal e dos
  estados visuais.
- **FR-026**: O aplicativo MUST incluir teste de banco que valide a criação da versão 1
  e o caminho de migração.
- **FR-027**: O build MUST usar catálogo de versões do Gradle e MUST manter chaves de
  assinatura fora do repositório.
- **FR-028**: O aplicativo MUST ter um Design System único, documentado em
  `docs/design-system.md`.
- **FR-029**: As cores MUST vir dos tokens de FR-006, com variantes clara e escura. A
  base inicial MUST ser a paleta padrão do Material 3, fixa, com cor dinâmica desligada.
- **FR-030**: Tipografia, espaçamentos, formas, bordas e elevações MUST vir dos tokens de
  FR-006.
- **FR-031**: O aplicativo MUST ter um componente padrão de cabeçalho com título, botão
  voltar e ações.
- **FR-032**: A navegação MUST seguir padrão único de hierarquia, posição e
  comportamento.
- **FR-033**: Os estados de tela MUST seguir `UiState` (Carregando, Conteúdo, Vazio,
  Erro). Sucesso e indisponibilidade MUST usar `FeedbackState` e componentes padrão.
- **FR-034**: Componentes reutilizáveis MUST ficar em catálogo único e MUST ser
  reutilizados por todas as telas.
- **FR-035**: Nenhuma tela MUST criar identidade visual própria; diferenças visuais ou
  comportamentais exigem justificativa funcional e aprovação.
- **FR-036**: Alterações de padrão global de UX/UI MUST ter análise de impacto e
  aprovação prévia.

### Requisitos Não Funcionais

- **NFR-001**: O app MUST mostrar a primeira tela em até 2 segundos em aparelho de faixa
  média, em inicialização fria.
- **NFR-002**: A navegação e a rolagem MUST manter 60 quadros por segundo em aparelho de
  faixa média.
- **NFR-003**: A estrutura MUST suportar milhares de registros sem bloquear a interface
  (RNF-001).
- **NFR-004**: O app MUST preservar dados em atualizações e migrações (RNF-009).
- **NFR-005**: O app MUST funcionar offline para as funções de fundação (RNF-002).
- **NFR-006**: A interface MUST atender a contraste mínimo de 4,5:1 para texto normal e
  3:1 para texto grande e componentes.
- **NFR-007**: A interface MUST funcionar de 320 dp a 1280 dp de largura, em retrato e
  paisagem.
- **NFR-008**: O app MUST NOT escrever dados financeiros sensíveis em logs (Constituição
  III).
- **NFR-009**: O código MUST passar no Android Lint sem erros e MUST seguir os padrões do
  AGENTS.md seção 7.
- **NFR-010**: Operações de banco MUST ocorrer fora da thread principal.

### Key Entities

- **AppMetadata**: registro interno de fundação com identificador do esquema e data de
  criação. Não contém dados financeiros. Serve para validar abertura e migração.
- **NavigationDestination**: identificador, rótulo, ícone e rota de cada destino
  principal.
- **UiState**: contrato de estado de tela com Carregando, Conteúdo, Vazio e Erro.
- **FeedbackState**: contrato de feedback com Sucesso e Indisponibilidade.
- **DomainError**: tipo de erro de domínio com categoria e mensagem para o usuário.

As entidades financeiras do Documento Mestre (seção 8) ficam fora desta SPEC.

---

## Restrições Arquiteturais

- **RA-001**: Kotlin, Jetpack Compose, Material Design 3, MVVM e Room são obrigatórios
  (Constituição II).
- **RA-002**: O projeto MUST ser organizado em módulos com dependências em uma direção:
  apresentação depende de domínio; dados dependem de domínio; domínio não depende de
  Android.
- **RA-003**: O domínio MUST NOT importar classes de Android, Room ou Compose.
- **RA-004**: As telas MUST observar estado imutável e enviar eventos ao ViewModel.
- **RA-005**: O acesso a dados MUST passar por repositórios; telas MUST NOT acessar o
  banco diretamente.
- **RA-006**: O banco MUST ter versão explícita e esquema exportado.
- **RA-007**: Nenhuma dependência nova MUST ser adicionada sem justificativa e aprovação
  (Constituição II).
- **RA-008**: A identidade visual MUST usar a paleta base do Material 3, fixa, definida
  por tokens; cor dinâmica do sistema MUST ficar desligada.
- **RA-009**: O Design System MUST ser a única fonte de tokens e componentes visuais.
  Telas MUST NOT definir cores, dimensões ou estilos fixos.
- **RA-010**: Componentes reutilizáveis novos MUST ser incorporados ao Design System
  antes de serem usados por outra tela.

---

## Critérios de Aceite

- **AC-001**: `assembleDebug` e `assembleRelease` concluem sem erro.
- **AC-002**: O app instala e abre no destino Painel.
- **AC-003**: Os cinco destinos abrem por toque e o item selecionado é indicado.
- **AC-004**: Voltar de um destino principal leva ao Painel; um segundo Voltar fecha o
  app.
- **AC-005**: Girar o aparelho mantém o destino atual.
- **AC-006**: Sair e voltar ao app restaura o destino atual.
- **AC-007**: Trocar o tema do sistema muda o app sem reiniciar.
- **AC-008**: Em tablet e em paisagem, a navegação usa trilho lateral e o conteúdo não é
  cortado.
- **AC-009**: Os estados Carregando, Vazio e Erro e os feedbacks Sucesso e
  Indisponibilidade aparecem com texto e ação acessíveis.
- **AC-010**: O banco Room cria a versão 1 e exporta o arquivo de esquema.
- **AC-011**: O teste de migração da versão 1 passa.
- **AC-012**: O app não declara permissão de internet.
- **AC-013**: O TalkBack anuncia o nome de cada destino e o estado selecionado.
- **AC-014**: Todos os alvos de toque medem ao menos 48 dp.
- **AC-015**: O Android Lint não reporta erros e nenhum texto fixo de interface.
- **AC-016**: Os testes unitários, de banco e de interface da fundação passam.
- **AC-017**: Nenhum dado financeiro aparece em logs.
- **AC-018**: Nenhuma chave de assinatura está no repositório.
- **AC-019**: Todas as telas usam apenas tokens de cor, tipografia, espaçamento e forma;
  não há valores visuais fixos em telas.
- **AC-020**: Todas as telas usam o cabeçalho padrão com título, voltar e ações.
- **AC-021**: Os estados de tela usam `UiState`; sucesso e indisponibilidade usam
  `FeedbackState` com componentes padronizados.
- **AC-022**: `docs/design-system.md` existe e cobre tokens, paleta, tipografia,
  espaçamentos, formas, componentes, cabeçalhos, navegação, estados, feedbacks,
  responsividade e acessibilidade.
- **AC-023**: Qualquer desvio visual está registrado com justificativa funcional e
  aprovação.
- **AC-024**: O destino Mais lista módulos futuros desabilitados, sem ação ao toque.

---

## Cenários de Teste

- **CT-001**: Abertura fria mostra o Painel em até 2 segundos (NFR-001).
- **CT-002**: Navegação pelos cinco destinos, ida e volta, sem destinos duplicados.
- **CT-003**: Botão Voltar a partir de cada destino.
- **CT-004**: Rotação em cada destino.
- **CT-005**: Recriação de processo com restauração do destino.
- **CT-006**: Alternância de tema claro e escuro com o app aberto.
- **CT-007**: Layout em 320 dp, 600 dp, 840 dp e 1280 dp de largura.
- **CT-008**: Layout em retrato e paisagem com fonte padrão e ampliada.
- **CT-009**: Estados de tela e feedbacks por tela, incluindo sucesso e
  indisponibilidade.
- **CT-010**: TalkBack em cada destino e em cada estado.
- **CT-011**: Criação do banco versão 1 e leitura de AppMetadata.
- **CT-012**: Migração simulada da versão 1 para a versão 2 em teste.
- **CT-013**: Inicialização sem rede, com modo avião.
- **CT-014**: Verificação de logs sem dados sensíveis.
- **CT-015**: Build de release com R8 e assinatura externa.
- **CT-016**: Inspeção de tokens: nenhuma cor ou dimensão fixa em telas.
- **CT-017**: Revisão do cabeçalho e da navegação em todas as telas.
- **CT-018**: Revisão dos estados e feedbacks nos temas claro e escuro.

---

## Dependências e Riscos

### Dependências

- Constituição v1.1.0 e Documento Mestre v1.1.0 aprovados.
- AGENTS.md v1.1.0.
- Android SDK, JDK 17 e Gradle disponíveis no ambiente de build.
- Decisões D-001 a D-005 aprovadas em 2026-12-25.
- SPECs 002 a 017 dependem desta fundação.

### Riscos

- **R-001**: Mudanças de versão do Hilt ou do KSP podem exigir ajuste de build.
- **R-002**: Versões de SDK e ferramentas divergentes do ambiente podem quebrar o build.
- **R-003**: Modularização excessiva pode aumentar o custo das primeiras SPECs.
- **R-004**: Mudanças de esquema nas próximas SPECs podem exigir migrações precoces.
- **R-005**: Navegação adaptativa aumenta a complexidade de teste.
- **R-006**: Regressões de acessibilidade são fáceis de introduzir sem testes.
- **R-007**: Falta de emulador ou aparelho de teste impede validar responsividade.

---

## Estratégia de Implementação

1. Criar o projeto Gradle com catálogo de versões e os módulos aprovados.
2. Configurar tema, tipografia, formas e componentes compartilhados.
3. Criar a navegação principal adaptativa com telas de fundação.
4. Configurar injeção de dependências aprovada.
5. Criar o banco Room versão 1, exportação de esquema e teste de migração.
6. Criar as abstrações de repositório e a implementação de AppMetadata.
7. Padronizar estados de interface e tratamento de erros.
8. Adicionar testes unitários, de banco e de interface.
9. Validar acessibilidade, responsividade e build de release.

A implementação começa após autorização explícita do proprietário.

---

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Um usuário consegue abrir o app e visitar os cinco destinos em menos de 60
  segundos, sem instruções.
- **SC-002**: 100% dos destinos abrem sem internet.
- **SC-003**: O app mostra a primeira tela em até 2 segundos em aparelho de faixa média.
- **SC-004**: 100% dos textos de interface vêm de recursos, sem texto fixo no código.
- **SC-005**: 100% dos destinos passam no teste de TalkBack e de alvo de toque de 48 dp.
- **SC-006**: O build de release conclui sem erro e sem chave no repositório.
- **SC-007**: Nenhum dado financeiro aparece em logs em nenhum cenário de teste.
- **SC-008**: 100% das telas usam apenas tokens e componentes do Design System.
- **SC-009**: Toda SPEC futura referencia o Design System e não cria identidade visual
  própria.

---

## Assumptions

- O idioma inicial é Português do Brasil; outros idiomas ficam para depois.
- Nesta SPEC o tema segue somente o sistema; a escolha manual fica na SPEC 016.
- A fundação usa a paleta base do Material 3, fixa, até a marca ser definida; a cor
  dinâmica fica desligada.
- A injeção de dependências usa Hilt, aprovado em 2026-12-25 (D-001).
- O banco de fundação tem apenas AppMetadata, sem tabelas financeiras.
- O ambiente de build usa JDK 17 e as versões estáveis atuais do Android Gradle Plugin,
  Kotlin e Compose.
- Não há dados reais nos testes; somente dados sintéticos.
- O APK de release é assinado fora do repositório.
- O Design System será documentado em `docs/design-system.md` e será a referência
  obrigatória para as próximas SPECs.

---

## Decisões de Arquitetura

| ID | Decisão | Escolha aprovada | Data |
|---|---|---|---|
| D-001 | Biblioteca de injeção de dependências | Hilt, com KSP | 2026-12-25 |
| D-002 | Versões mínima e alvo do Android | minSdk 26, targetSdk 36, compileSdk 36 | 2026-12-25 |
| D-003 | Modularização inicial | `app`, `core:ui`, `core:domain`, `core:data`; módulos de feature criados por SPEC | 2026-12-25 |
| D-004 | Paleta de marca e cor dinâmica | Paleta base do Material 3, fixa, sem cor dinâmica | 2026-12-25 |
| D-005 | Dependências de navegação, adaptação e teste | Navigation Compose, Material 3 Window Size Class, JUnit 4, kotlinx-coroutines-test, Room testing, Compose UI Test, AndroidX Test e Hilt testing | 2026-12-25 |

Todas as decisões estão aprovadas. A implementação pode começar após autorização
explícita do proprietário.
