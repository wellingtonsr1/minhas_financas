# Tasks: Fundação do Aplicativo Minhas Finanças

**Input**: Design documents from `/specs/001-fundacao-aplicativo/`

**Prerequisites**: plan.md, spec.md

**Tests**: Incluídos. A Constituição (X) e o AGENTS.md (13) exigem testes.

**Organization**: Tarefas agrupadas por história de usuário para permitir entrega e teste
independentes.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode rodar em paralelo (arquivos diferentes, sem dependência)
- **[Story]**: história de usuário da spec (US1 a US5)
- Caminhos de arquivo exatos

## Path Conventions

Projeto Android modular na raiz do repositório: `app/`, `core/ui/`, `core/domain/`,
`core/data/`. Pacote base: `br.com.minhasfinancas`.

## Decisões aprovadas

D-001 (Hilt), D-002 (minSdk 26, targetSdk 36) e D-003 (quatro módulos) foram aprovadas em
2026-12-25. Não há bloqueio de decisão. A implementação exige autorização explícita.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Inicialização do projeto e da estrutura de build

- [x] T001 Criar `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties` e `gradle/libs.versions.toml` com versões estáveis de AGP, Kotlin e Compose (D-002)
- [x] T002 [P] Criar os módulos `core/domain/build.gradle.kts`, `core/data/build.gradle.kts`, `core/ui/build.gradle.kts` e `app/build.gradle.kts` (D-003)
- [x] T003 [P] Configurar `app/src/main/AndroidManifest.xml` com nome do app, tema e ausência de permissão de internet
- [x] T004 [P] Configurar `keystore.properties` fora do repositório e a assinatura de release no `app/build.gradle.kts`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Base que todas as histórias usam

**⚠️ CRITICAL**: Nenhuma história começa antes desta fase.

- [x] T005 [P] Criar tokens de tema em `core/ui/src/main/kotlin/br/com/minhasfinancas/ui/theme/` (Color.kt, Type.kt, Shape.kt, Dimens.kt, Theme.kt)
- [x] T006 [P] Criar `core/ui/src/main/kotlin/br/com/minhasfinancas/ui/state/UiState.kt` com Loading, Content, Empty e Error, e `FeedbackState.kt` com Success e Unavailable
- [x] T007 [P] Criar `core/domain/src/main/kotlin/br/com/minhasfinancas/domain/error/DomainError.kt`
- [x] T008 Configurar Hilt (D-001) em `app/src/main/kotlin/br/com/minhasfinancas/app/MinhasFinancasApplication.kt` e no `AndroidManifest.xml`
- [x] T009 [P] Criar `core/domain/src/main/kotlin/br/com/minhasfinancas/domain/model/AppMetadata.kt`
- [x] T010 [P] Criar `core/domain/src/main/kotlin/br/com/minhasfinancas/domain/repository/AppMetadataRepository.kt`
- [x] T011 Criar banco Room versão 1 em `core/data/src/main/kotlin/br/com/minhasfinancas/data/db/` (AppDatabase, AppMetadataEntity, AppMetadataDao) com `exportSchema = true`
- [x] T012 Configurar exportação de esquema em `core/data/schemas/` e estratégia de migração explícita sem fallback destrutivo
- [x] T013 Implementar `core/data/src/main/kotlin/br/com/minhasfinancas/data/repository/AppMetadataRepositoryImpl.kt`
- [x] T014 [P] Criar textos pt-BR em `app/src/main/res/values/strings.xml`
- [x] T015 [P] Criar `app/src/main/kotlin/br/com/minhasfinancas/app/navigation/AppDestination.kt` com os cinco destinos

**Checkpoint**: Tema, estado, erros, banco e repositórios prontos.

---

## Phase 3: User Story 1 - Abrir o app e navegar (Priority: P1) 🎯 MVP

**Goal**: App abre no Painel e navega pelos cinco destinos.

**Independent Test**: Instalar o APK de debug, percorrer os destinos e usar o botão Voltar.

### Testes

- [x] T016 [P] [US1] Teste de navegação pelos cinco destinos em `app/src/androidTest/kotlin/br/com/minhasfinancas/app/navigation/MainNavigationTest.kt`
- [x] T017 [P] [US1] Teste do botão Voltar em `app/src/androidTest/kotlin/br/com/minhasfinancas/app/navigation/BackNavigationTest.kt`

### Implementação

- [x] T018 [US1] Criar `app/src/main/kotlin/br/com/minhasfinancas/app/navigation/AppNavHost.kt`
- [x] T019 [US1] Criar `app/src/main/kotlin/br/com/minhasfinancas/app/MainActivity.kt` com `MinhasFinancasApp` e o host de navegação
- [x] T020 [P] [US1] Criar as telas de fundação dos cinco destinos em `app/src/main/kotlin/br/com/minhasfinancas/app/feature/`, com lista de módulos futuros desabilitados em Mais
- [x] T021 [US1] Ligar textos, ícones e seleção dos destinos em `AppDestination.kt`

**Checkpoint**: US1 funcional e testável sozinha.

---

## Phase 4: User Story 2 - Tema claro e escuro (Priority: P2)

**Goal**: O app segue o tema do sistema, sem reiniciar.

**Independent Test**: Trocar o tema do sistema com o app aberto e conferir as cores.

### Testes

- [x] T022 [P] [US2] Teste de esquema claro e escuro em `app/src/androidTest/kotlin/br/com/minhasfinancas/app/theme/ThemeTest.kt`

### Implementação

- [x] T023 [US2] Aplicar `MinhasFinancasTheme` em `MainActivity.kt` com `isSystemInDarkTheme()`
- [x] T024 [US2] Definir cores de sistema, barras e fundo em `core/ui/.../theme/Theme.kt` (edge-to-edge e insets)
- [x] T025 [P] [US2] Definir a paleta base do Material 3 e o contraste em `core/ui/.../theme/Color.kt`

**Checkpoint**: US2 funcional sem afetar US1.

---

## Phase 5: User Story 3 - Tablet e paisagem (Priority: P2)

**Goal**: Layout adaptativo em telas compactas, médias e expandidas.

**Independent Test**: Rodar em 320 dp, 600 dp e 840 dp, em retrato e paisagem.

### Testes

- [x] T026 [P] [US3] Teste de layout adaptativo em 320, 600, 840 e 1280 dp em `app/src/androidTest/kotlin/br/com/minhasfinancas/app/navigation/AdaptiveLayoutTest.kt`

### Implementação

- [x] T027 [US3] Criar `app/src/main/kotlin/br/com/minhasfinancas/app/navigation/AdaptiveNavigation.kt` com barra inferior e trilho
- [x] T028 [US3] Tratar insets e largura máxima de conteúdo em `core/ui/.../component/ScreenScaffold.kt`
- [x] T029 [US3] Ajustar telas de fundação para fonte ampliada e paisagem

**Checkpoint**: US3 funcional com US1.

---

## Phase 6: User Story 4 - Estados de carregamento, vazio e erro (Priority: P3)

**Goal**: Estados padronizados e acessíveis em todas as telas.

**Independent Test**: Forçar cada estado em uma tela de fundação.

### Testes

- [x] T030 [P] [US4] Teste dos componentes de estado em `app/src/androidTest/kotlin/br/com/minhasfinancas/app/state/ScreenStateTest.kt`

### Implementação

- [x] T031 [US4] Criar `core/ui/.../component/LoadingState.kt`, `EmptyState.kt` e `ErrorState.kt`
- [x] T032 [US4] Ligar os estados nas telas de fundação usando `UiState`
- [x] T033 [US4] Mapear `DomainError` para texto em `core/ui/.../state/ErrorMessages.kt`

**Checkpoint**: US4 funcional em todas as telas.

---

## Phase 7: User Story 5 - Preservar o destino atual (Priority: P3)

**Goal**: Rotação e recriação de processo mantêm o destino.

**Independent Test**: Girar o aparelho e reabrir o app em cada destino.

### Testes

- [x] T034 [P] [US5] Teste de restauração de destino em `app/src/androidTest/kotlin/br/com/minhasfinancas/app/navigation/StateRestorationTest.kt`

### Implementação

- [x] T035 [US5] Salvar e restaurar a pilha em `AppNavHost.kt` com estado salvo
- [x] T036 [US5] Criar ViewModel de fundação com `SavedStateHandle` em `app/.../navigation/AppViewModel.kt`

**Checkpoint**: US5 funcional em todos os destinos.

---

## Phase 8: Polish & Cross-Cutting Concerns

- [x] T037 [P] Passar Android Lint sem erro em `./gradlew lintDebug`
- [x] T038 [P] Revisar rótulos de acessibilidade e alvos de 48 dp em `core/ui/.../component/`
- [x] T039 [P] Configurar R8 e `minifyEnabled` no build de release em `app/build.gradle.kts`
- [x] T040 Criar teste de banco em `core/data/src/test/kotlin/br/com/minhasfinancas/data/db/AppDatabaseTest.kt`
- [x] T041 Criar teste de migração em `core/data/src/test/kotlin/br/com/minhasfinancas/data/db/MigrationTest.kt`
- [x] T042 Atualizar `README.md` com comandos de build e teste
- [x] T043 Rodar a validação do `plan.md` (build, testes, lint, acessibilidade, offline, desempenho, logs e volume) e registrar em `docs/validacao.md`
- [x] T044 [P] Teste unitário do ViewModel de navegação em `app/src/test/kotlin/br/com/minhasfinancas/app/navigation/AppViewModelTest.kt`
- [x] T045 [P] Teste unitário do repositório em `core/data/src/test/kotlin/br/com/minhasfinancas/data/repository/AppMetadataRepositoryTest.kt`
- [x] T053 [P] Criar `docs/validacao.md` e registrar a abertura fria com `adb shell am start -W` (CT-001)
- [x] T054 [P] Verificar 60 quadros por segundo com `adb shell dumpsys gfxinfo` e registrar em `docs/validacao.md` (NFR-002)
- [x] T055 [P] Criar teste de acessibilidade em `app/src/androidTest/kotlin/br/com/minhasfinancas/app/accessibility/AccessibilityTest.kt` (rótulos, TalkBack e 48 dp)
- [x] T056 Testar o app em modo avião e registrar em `docs/validacao.md` (CT-013)
- [x] T057 [P] Verificar logs com `adb logcat` durante os fluxos e registrar em `docs/validacao.md` (CT-014)
- [x] T058 [P] Criar teste de volume com 10.000 registros sintéticos em `core/data/src/test/kotlin/br/com/minhasfinancas/data/db/VolumeTest.kt` (NFR-003)
- [x] T059 [P] Criar teste de threading do banco em `core/data/src/test/kotlin/br/com/minhasfinancas/data/db/ThreadingTest.kt` (NFR-010)

---

## Phase 9: Design System (transversal)

**Purpose**: Formalizar o padrão global de UX/UI exigido pela Constituição XIII.

- [x] T046 Criar `docs/design-system.md` com tokens, paleta, tipografia, espaçamentos, formas, componentes, cabeçalhos, navegação, estados, responsividade e acessibilidade
- [x] T047 [P] Criar `core/ui/src/main/kotlin/br/com/minhasfinancas/ui/component/AppTopBar.kt` com título, voltar e ações
- [x] T048 [P] Criar `core/ui/src/main/kotlin/br/com/minhasfinancas/ui/component/SuccessState.kt` e `UnavailableState.kt` usando `FeedbackState`
- [x] T049 [P] Criar `core/ui/src/main/kotlin/br/com/minhasfinancas/ui/component/AppCard.kt`, `AppTextField.kt` e `AppDialog.kt`
- [x] T050 [P] Criar teste de consistência do Design System em `app/src/androidTest/kotlin/br/com/minhasfinancas/app/designsystem/DesignSystemConsistencyTest.kt`
- [x] T051 Revisar as telas de fundação para remover cores, dimensões e estilos fixos e usar apenas tokens
- [x] T052 Registrar em `docs/design-system.md` os desvios aprovados e suas justificativas

**Checkpoint**: Design System documentado e usado por todas as telas de fundação.

---

## Dependencies & Execution Order

### Phase Dependencies

- Setup (Phase 1): começa com as decisões aprovadas.
- Foundational (Phase 2): depende de Setup; bloqueia as histórias.
- US1 a US5: dependem da Phase 2.
- Design System (Phase 9): depende da Phase 2 e das histórias; alimenta as SPECs futuras.
- Polish: depende das histórias e do Design System.

### Within Each User Story

- Testes antes da implementação, e devem falhar antes.
- Modelos antes de repositórios; repositórios antes das telas.

### Parallel Opportunities

- T002, T003, T004.
- T005, T006, T007, T009, T010, T014, T015.
- Testes de histórias diferentes (T016, T017, T022, T026, T030, T034).
- T037, T038, T039.
- T047, T048, T049, T050.
- T053, T054, T055, T057, T058, T059.

---

## Implementation Strategy

### MVP First

1. Phase 1 e Phase 2.
2. US1.
3. Validar US1 isolada.

### Incremental Delivery

1. US1 (navegação) → validar.
2. US2 e US3 (tema e responsividade) → validar.
3. US4 e US5 (estados e restauração) → validar.
4. Phase 8 (qualidade e release).

---

## Notes

- [P] = arquivos diferentes, sem dependência.
- Não iniciar implementação sem aprovação explícita.
- Não criar tabelas financeiras nesta SPEC.
- Não commitar sem autorização (AGENTS.md 15).
