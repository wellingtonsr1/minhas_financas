# Implementation Plan: Fundação do Aplicativo Minhas Finanças

**Branch**: `001-fundacao-aplicativo` | **Date**: 2026-12-25 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-fundacao-aplicativo/spec.md`

## Summary

Criar a fundação do app Android: projeto Gradle modular, Design System com tokens e
componentes, tema Material Design 3, navegação principal adaptativa com cinco destinos,
banco Room versão 1 com esquema exportado, abstrações de repositório, estados de
interface padronizados e infraestrutura de testes.

Sem funcionalidades financeiras. O resultado é um app que compila, instala, abre no
Painel, navega entre os destinos e funciona offline.

## Technical Context

**Language/Version**: Kotlin 2.x (versão estável atual), JDK 17.

**Primary Dependencies**: Jetpack Compose com BOM, Material Design 3, Navigation Compose,
Room com KSP, Coroutines e Flow, Hilt com KSP (D-001 aprovado), AndroidX Lifecycle e
ViewModel Compose, Material 3 Window Size Class. Navigation Compose, Window Size Class e
bibliotecas de teste aprovadas em D-005.

**Storage**: Room local, esquema exportado em `core/data/schemas`.

**Testing**: JUnit 4, kotlinx-coroutines-test, Room testing (banco em memória), Compose UI
Test, AndroidX Test, Hilt testing (se Hilt aprovado).

**Target Platform**: Android, minSdk 26, targetSdk 36, compileSdk 36 (D-002 aprovado).

**Project Type**: mobile-app (Android nativo).

**Performance Goals**: primeira tela em até 2 s em inicialização fria; 60 fps em navegação
e rolagem em aparelho de faixa média.

**Constraints**: offline, sem permissão de rede, sem dados financeiros em logs, migrações
não destrutivas, contraste e alvos de toque acessíveis, Design System único como fonte de
tokens e componentes.

**Scale/Scope**: 5 destinos de navegação, 1 tabela interna, 4 módulos Gradle, cerca de 12
telas/estados de teste.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Princípio | Situação | Evidência |
|---|---|---|
| I — Governança e autonomia | PASS | Escopo definido; nada removido; decisões D-001 a D-005 aprovadas em 2026-12-25 |
| II — Arquitetura e tecnologias | PASS | Kotlin, Compose, MD3, MVVM, Room, camadas separadas |
| III — Segurança e privacidade | PASS | Sem log de dados financeiros; sem rede; PIN/biometria ficam na SPEC 015 |
| IV — Integridade dos dados | PASS | Room versão 1, esquema exportado, migração explícita |
| V — Funcionamento offline | PASS | Sem permissão de internet; dados locais |
| VI — UX/UI e identidade | PASS | Tema claro/escuro, tokens únicos, responsivo, animações discretas |
| VII — Acessibilidade | PASS | Rótulos, 48 dp, contraste, fonte ampliada, TalkBack |
| VIII — Desempenho e estabilidade | PASS | Metas de inicialização e quadros; banco fora da thread principal |
| IX — Backup e recuperação | N/A | Fora desta SPEC; nenhuma decisão contrária |
| X — Testes e qualidade | PASS | Testes unitários, de banco, de interface e de migração previstos |
| XI — Documentação e rastreabilidade | PASS | spec, plan, tasks e checklist com IDs rastreáveis |
| XII — Evolução e controle | PASS | Escopo fechado; módulos de feature virão por SPEC |
| XIII — Consistência visual e Design System | PASS | Design System em `core/ui` e em `docs/design-system.md` |

Sem violações. D-001 a D-005 foram aprovadas em 2026-12-25.

## Project Structure

### Documentation (this feature)

```text
specs/001-fundacao-aplicativo/
├── spec.md
├── plan.md
├── tasks.md
└── checklists/
    └── requirements.md

docs/
├── design-system.md
└── validacao.md
```

`research.md`, `data-model.md`, `quickstart.md` e `contracts/` não foram criados como
arquivos separados. As decisões técnicas estão neste plano (Research), o modelo de dados
está na seção Data Model e os comandos de validação estão na seção Validation. Não há
contrato externo, porque o app não expõe API.

### Source Code (repository root)

```text
minhas_financas/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   └── libs.versions.toml
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── kotlin/br/com/minhasfinancas/app/
│       │   │   ├── MainActivity.kt
│       │   │   ├── MinhasFinancasApplication.kt
│       │   │   ├── navigation/
│       │   │   │   ├── AppDestination.kt
│       │   │   │   ├── AppNavHost.kt
│       │   │   │   └── AdaptiveNavigation.kt
│   │   │   ├── feature/ (telas de fundação)
│   │   │   └── di/
│       │   └── res/
│       │       ├── values/strings.xml
│       │       ├── values-en/ (reservado)
│       │       └── mipmap-*/
│       ├── test/kotlin/br/com/minhasfinancas/app/
│       └── androidTest/kotlin/br/com/minhasfinancas/app/
├── core/
│   ├── ui/
│   │   ├── build.gradle.kts
│   │   └── src/main/kotlin/br/com/minhasfinancas/ui/
│   │       ├── theme/ (Color, Type, Shape, Dimens, Theme)
│   │       ├── component/ (ScreenScaffold, AppTopBar, Loading, Empty, Error, Success,
│   │       │                Unavailable, AppButton, AppCard, AppTextField, AppDialog)
│   │       └── state/ (UiState)
│   ├── domain/
│   │   ├── build.gradle.kts
│   │   └── src/main/kotlin/br/com/minhasfinancas/domain/
│   │       ├── model/AppMetadata.kt
│   │       ├── repository/AppMetadataRepository.kt
│   │       └── error/DomainError.kt
│   └── data/
│       ├── build.gradle.kts
│       ├── schemas/
│       └── src/main/kotlin/br/com/minhasfinancas/data/
│           ├── db/ (AppDatabase, AppMetadataEntity, AppMetadataDao)
│           └── repository/AppMetadataRepositoryImpl.kt
└── feature/ (reservado; criado nas SPECs seguintes)
```

**Structure Decision**: Quatro módulos Gradle. `core:domain` é Kotlin puro, sem Android.
`core:data` depende de `core:domain`. `core:ui` depende de `core:domain` para tipos de
estado. `app` depende dos três e monta a navegação e a injeção de dependências. Módulos de
feature serão criados quando uma SPEC precisar de telas próprias (D-003).

## Phase 0: Research

| ID | Questão | Decisão proposta | Justificativa |
|---|---|---|---|
| D-001 | Injeção de dependências | Hilt com KSP (aprovado) | Integração oficial com ViewModel, Compose e testes; menos código manual |
| D-002 | Versões de SDK | minSdk 26, targetSdk 36, compileSdk 36 (aprovado) | Cobertura ampla de aparelhos; alvo atual; APIs modernas de acessibilidade |
| D-003 | Modularização | `app`, `core:ui`, `core:domain`, `core:data` (aprovado) | Isola domínio e dados; evita módulos vazios cedo |
| D-004 | Identidade visual | Paleta base Material 3 fixa; cor dinâmica desligada (resolvida em 2026-12-25) | Consistência entre aparelhos e temas (Constituição VI) |
| R-101 | Navegação | Navigation Compose com rotas tipadas (aprovado em D-005) | Biblioteca oficial; testável; suporta estado salvo |
| R-102 | Adaptação de tela | Material 3 Window Size Class (aprovado em D-005) | Barra inferior em compacto; trilho em médio e expandido |
| R-103 | Estado de tela | `UiState` selado com Loading, Content, Empty e Error | Contrato único; testável; evita estado inválido |
| R-104 | Erros | `DomainError` selado com mapeamento para texto | Mensagem ao usuário separada do detalhe técnico |
| R-105 | Banco | Room 1 com `exportSchema = true` e migrações explícitas | Rastreabilidade e teste de migração (Constituição IV) |
| R-106 | Chaves de assinatura | `keystore.properties` fora do repositório | Segurança (AGENTS.md 10) |
| R-107 | Design System | Tokens em `core/ui/theme`, componentes em catálogo único e guia em `docs/design-system.md` | Consistência global (Constituição XIII, RNF-011) |

## Phase 1: Design

### Data Model

**AppMetadata** (única tabela da fundação)

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | INT | Chave primária; valor fixo 1 |
| `schemaVersion` | INT | Versão do esquema; inicia em 1 |
| `createdAt` | LONG | Data de criação em epoch millis |

Regras:

- `AppDatabase` tem `version = 1` e `exportSchema = true`.
- O arquivo de esquema fica em `core/data/schemas/` e é versionado.
- Release não usa `fallbackToDestructiveMigration`.
- Teste de migração cobre o caminho 1 → 2 com um esquema de teste.
- Nenhuma tabela financeira nesta SPEC.

### Interfaces

- `AppMetadataRepository`: `suspend fun read(): AppMetadata?` e
  `suspend fun ensureInitialized(): AppMetadata`.
- `UiState<T>`: `Loading`, `Content(data)`, `Empty`, `Error(DomainError)`.
- `FeedbackState`: `Success` e `Unavailable`, exibidos por componentes padrão.
- `AppDestination`: `Painel`, `Movimentacoes`, `Contas`, `Planejamento`, `Mais`, cada um
  com rota, rótulo e ícone.

### Validation

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
./gradlew test
./gradlew lintDebug
./gradlew connectedDebugAndroidTest   # exige emulador ou aparelho
adb shell am start -W br.com.minhasfinancas   # abertura fria (CT-001)
adb shell dumpsys gfxinfo br.com.minhasfinancas  # quadros (NFR-002)
```

Critérios de saída: build sem erro, testes unitários e de banco verdes, testes de
interface e acessibilidade verdes no emulador, Lint sem erro, esquema exportado presente,
resultados de abertura fria, quadros, logs e volume registrados em `docs/validacao.md` e
`docs/design-system.md` preenchido.

## Constitution Check (pós-design)

O design mantém as camadas separadas, não adiciona tabelas financeiras, não usa rede,
não expõe dados sensíveis e centraliza tokens e componentes no Design System. A checagem
continua PASS; D-001 a D-005 aprovadas em 2026-12-25.

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|---|---|---|
| Quatro módulos Gradle | Isolar domínio puro e dados; preparar SPECs 002–017 | Módulo único mistura camadas e dificulta testes sem Android |
| Hilt (D-001) | Injeção padrão em ViewModel, Compose e testes | Injeção manual cresce com os módulos e perde testabilidade |
| Navigation Compose | Navegação oficial, com estado salvo e teste | Navegação manual duplica pilha e quebra o botão Voltar |
| Design System único | Garantir consistência entre todas as SPECs | Estilos por tela geram divergência visual e retrabalho |
