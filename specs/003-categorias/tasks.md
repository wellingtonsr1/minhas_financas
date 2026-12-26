# Tasks: Módulo de Categorias

**Input**: Design documents from `/specs/003-categorias/`

**Prerequisites**: plan.md, spec.md

**Tests**: Incluídos. A Constituição X exige testes.

**Organization**: Tarefas por história de usuário, com bloqueios explícitos.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode rodar em paralelo (arquivos diferentes)
- **[Story]**: US1 a US5
- Caminhos exatos

## Decisões aprovadas

Todas as decisões aprovadas em 2026-12-25.

---

## Phase 1: Setup

- [x] T001 Criar `feature/categories/build.gradle.kts` e incluir `:feature:categories` em `settings.gradle.kts`
- [x] T002 Ligar `implementation(project(":feature:categories"))` no `app/build.gradle.kts`
- [x] T003 Criar textos pt-BR do módulo em `feature/categories/src/main/res/values/strings.xml`
- [x] T004 Criar `feature/categories/src/main/AndroidManifest.xml`
- [x] T004a Configurar o plugin Hilt e o KSP no `feature/categories/build.gradle.kts`

---

## Phase 2: Foundational

- [x] T005 [P] Criar `core/domain/src/main/kotlin/br/com/minhasfinancas/domain/model/Category.kt`
- [x] T006 [P] Criar `core/domain/src/main/kotlin/br/com/minhasfinancas/domain/model/CategoryType.kt` e `CategoryStatus.kt`
- [x] T007 [P] Criar `core/domain/src/main/kotlin/br/com/minhasfinancas/domain/repository/CategoryRepository.kt`
- [x] T008 Criar `core/data/src/main/kotlin/br/com/minhasfinancas/data/db/CategoryEntity.kt` e `CategoryDao.kt` com índices
- [x] T009 Atualizar `AppDatabase.kt` para versão 3, entidade e esquema exportado
- [x] T010 Criar `core/data/src/main/kotlin/br/com/minhasfinancas/data/db/Migrations.kt` com a migração 2 → 3
- [x] T011 Criar teste de migração em `core/data/src/androidTest/.../db/Migration2To3Test.kt`
- [x] T012 Implementar `core/data/src/main/kotlin/br/com/minhasfinancas/data/repository/CategoryRepositoryImpl.kt`
- [x] T013 Criar `core/data/src/main/kotlin/br/com/minhasfinancas/data/di/CategoriesModule.kt`
- [x] T014 Criar casos de uso de categoria em `core/domain/src/main/kotlin/br/com/minhasfinancas/domain/usecase/` (criar, editar, arquivar, reativar)
- [x] T015 Criar testes de banco em `core/data/src/androidTest/.../db/CategoryDaoTest.kt`

**Checkpoint**: domínio, banco v3 e repositório prontos.

---

## Phase 3: User Story 1 - Cadastrar categoria (Priority: P1) 🎯 MVP

**Goal**: Criar uma categoria de receita ou despesa com nome, cor e ícone.

- [x] T016 [US1] Criar ViewModel de cadastro em `feature/categories/src/main/.../form/CategoryFormViewModel.kt`
- [x] T017 [US1] Criar tela de cadastro em `feature/categories/src/main/.../form/CategoryFormScreen.kt`
- [x] T018 [US1] Adicionar validação de nome (1 a 40 caracteres)
- [x] T019 [US1] Adicionar aviso de nome duplicado
- [x] T020 [US1] Criar testes de ViewModel em `feature/categories/src/test/.../CategoryFormViewModelTest.kt`

---

## Phase 4: User Story 2 - Criar subcategoria (Priority: P2)

**Goal**: Criar uma subcategoria vinculada a uma categoria pai.

- [x] T021 [US2] Adicionar suporte a parentId no formulário
- [x] T022 [US2] Validar que o pai existe e tem o mesmo tipo
- [x] T023 [US2] Criar testes de subcategoria em `core/data/src/androidTest/.../db/SubcategoryTest.kt`

---

## Phase 5: User Story 3 - Editar categoria (Priority: P2)

**Goal**: Editar nome, cor e ícone de uma categoria.

- [x] T024 [US3] Reutilizar formulário no modo edição
- [x] T025 [US3] Garantir que o histórico associado reflita o novo nome

---

## Phase 6: User Story 4 - Arquivar e reativar (Priority: P2)

**Goal**: Arquivar e reativar categorias com preservação do histórico.

- [x] T026 [US4] Implementar arquivamento com confirmação
- [x] T027 [US4] Implementar reativação
- [x] T028 [US4] Criar testes de arquivamento em `feature/categories/src/test/.../CategoryArchiveTest.kt`

---

## Phase 7: User Story 5 - Pesquisar e filtrar (Priority: P3)

**Goal**: Pesquisar por nome e filtrar por tipo e status.

- [x] T029 [US5] Criar tela de lista em `feature/categories/src/main/.../list/CategoryListScreen.kt`
- [x] T030 [US5] Adicionar campo de pesquisa
- [x] T031 [US5] Adicionar filtros de tipo e status
- [x] T032 [US5] Adicionar ordenação manual e alfabética

---

## Phase 8: Polish

- [x] T033 Atualizar navegação do app para incluir destinos de categorias
- [x] T034 Atualizar `docs/validacao.md` com resultados de testes
- [x] T035 Executar `./gradlew :feature:categories:test` e `:core:data:test`

---

## Dependências

- Phase 2 bloqueia todas as user stories.
- US1 bloqueia US2, US3, US4, US5.

## Estratégia de MVP

Implementar apenas a US1 (cadastro) como MVP mínimo.

