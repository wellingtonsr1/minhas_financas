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

