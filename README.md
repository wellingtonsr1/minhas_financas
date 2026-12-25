# Minhas Finanças

Aplicativo Android de controle financeiro pessoal, offline, com Kotlin, Jetpack Compose,
Material Design 3, MVVM e Room.

## Documentação

- Constituição: `.specify/memory/constitution.md`
- Documento Mestre: `docs/DOCUMENTO_MESTRE.md`
- Design System: `docs/design-system.md`
- Validação: `docs/validacao.md`
- SPEC 001: `specs/001-fundacao-aplicativo/`

## Estrutura

```text
app/            Aplicativo, navegação e telas de fundação
core/domain/    Modelos, erros e interfaces de repositório
core/data/      Room, DAOs e implementação de repositórios
core/ui/        Tema, tokens e componentes compartilhados
```

## Requisitos

- JDK 17
- Android SDK com API 36
- Gradle 8.11.1 (wrapper)

## Comandos

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew lintDebug
./gradlew :app:assembleRelease
./gradlew connectedDebugAndroidTest   # exige emulador
```

## Configuração local

Crie `local.properties` com `sdk.dir=/caminho/do/android-sdk`.

Para assinar o release, crie `keystore.properties` fora do repositório com
`storeFile`, `storePassword`, `keyAlias` e `keyPassword`.
