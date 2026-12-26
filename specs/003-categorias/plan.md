# Implementation Plan: Módulo de Categorias

**Branch**: `003-categorias` | **Date**: 2026-12-25 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/003-categorias/spec.md`

## Summary

Criar o módulo de categorias e subcategorias sobre a fundação da SPEC 001 e as contas da
SPEC 002. Inclui cadastro, edição, listagem, pesquisa, filtros, ordenação, arquivamento
e reativação. Categorias têm tipo (receita/despesa), cor e ícone. Subcategorias têm um
nível (recomendação pendente de aprovação).

Inclui o módulo `feature:categories`, o Room versão 3 com a tabela `categories` e a
migração 2 para 3.

## Technical Context

**Language/Version**: Kotlin 2.1.0, JDK 17.

**Primary Dependencies**: as da SPEC 001 e SPEC 002 (Compose, Material 3, Navigation
Compose, Room, Hilt, Coroutines/Flow). Nenhuma dependência nova.

**Storage**: Room versão 3. Nova tabela: `categories`. Esquema exportado em
`core/data/schemas`.

**Testing**: JUnit 4, coroutines-test, Room testing e MigrationTestHelper, Compose UI
Test, AndroidX Test.

**Target Platform**: Android, minSdk 26, targetSdk 36.

**Project Type**: mobile-app Android, modular.

**Performance Goals**: lista com até 500 categorias em até 200 ms.

**Constraints**: offline, sem permissão de rede, migração sem perda, Design System
obrigatório, sem nova dependência, sem integração bancária.

**Scale/Scope**: 3 telas (lista, formulário, detalhe) mais diálogos, 1 tabela, 5
histórias de usuário.

## Constitution Check

*GATE: Must pass before Phase 0. Re-check after Phase 1.*

| Princípio | Situação | Evidência |
|---|---|---|
| I — Governança | PASS | Escopo da SPEC 003; decisões pendentes listadas; sem remoção de funcionalidade |
| II — Arquitetura | PASS | Módulos existentes + `feature:categories`; sem dependência nova |
| III — Segurança | PASS | Sem rede; sem valores em logs |
| IV — Integridade dos dados | PASS | Migração testada; histórico preservado |
| V — Offline | PASS | Dados locais, sem internet |
| VI — UX/UI | PASS | Design System, temas, responsividade |
| VII — Acessibilidade | PASS | Rótulos, 48 dp, contraste, fonte ampliada |
| VIII — Desempenho | PASS | Índices e metas de consulta |
| IX — Backup | N/A | Fora desta SPEC |
| X — Testes | PASS | Unitários, banco, migração, interface |
| XI — Documentação | PASS | spec, plan, tasks e checklist |
| XII — Evolução | PASS | Tipos por código estável; reutilizado pela SPEC 004 |
| XIII — Design System | PASS | Somente tokens e componentes da SPEC 001 |

Sem violações. Decisões pendentes (D-CAT-1 a D-CAT-5) requerem aprovação antes da
implementação.

## Project Structure

### Documentation (this feature)

```text
specs/003-categorias/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
└── tasks.md
```

### Source Code (repository root)

```text
core/
├── domain/src/main/kotlin/br/com/minhasfinancas/domain/
│   ├── model/
│   │   ├── Category.kt
│   │   └── CategoryType.kt
│   ├── repository/
│   │   └── CategoryRepository.kt
│   └── usecase/
│       ├── CreateCategory.kt
│       ├── UpdateCategory.kt
│       ├── ArchiveCategory.kt
│       └── ReactivateCategory.kt
├── data/src/main/kotlin/br/com/minhasfinancas/data/
│   ├── db/
│   │   ├── CategoryEntity.kt
│   │   ├── CategoryDao.kt
│   │   └── Migrations.kt (MIGRATION_2_3)
│   ├── repository/
│   │   └── CategoryRepositoryImpl.kt
│   └── di/
│       └── CategoriesModule.kt
└── ui/ (sem alteração; reutiliza componentes da SPEC 001)
feature/
└── categories/
    ├── build.gradle.kts
    └── src/...
```

**Structure Decision**: Seguir o padrão da SPEC 002: módulo `feature:categories`, entidades
e DAOs em `core:data`, modelos e casos de uso em `core:domain`.

## Complexity Tracking

Sem violações. Todas as decisões aprovadas dependem de autorização do usuário.

