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
