# Design System — Minhas Finanças

Versão 1.0.0 · 2026-12-25 · Referência obrigatória para todas as SPECs.

## 1. Tokens

Os tokens ficam em `core/ui/src/main/kotlin/br/com/minhasfinancas/ui/theme/`.

| Arquivo | Conteúdo |
|---|---|
| `Color.kt` | Paleta clara e escura |
| `Type.kt` | Tipografia |
| `Shape.kt` | Formas |
| `Dimens.kt` | Espaçamentos e dimensões |
| `Theme.kt` | Tema Compose |

Regra: telas não definem cores, dimensões ou estilos fixos. Usam apenas tokens e
componentes.

## 2. Paleta

Base: paleta padrão do Material 3, fixa. Cor dinâmica desligada (D-004).

| Token | Claro | Escuro |
|---|---|---|
| primary | `#6750A4` | `#D0BCFF` |
| secondary | `#625B71` | `#CCC2DC` |
| tertiary | `#7D5260` | `#EFB8C8` |

## 3. Tipografia

`AppTypography` usa a escala padrão do Material 3. Títulos de tela usam
`titleLarge`; títulos de seção, `titleMedium`; corpo, `bodyMedium`; apoio,
`bodySmall`.

## 4. Espaçamentos

| Token | Valor |
|---|---|
| `SpaceXs` | 4 dp |
| `SpaceSm` | 8 dp |
| `SpaceMd` | 16 dp |
| `SpaceLg` | 24 dp |
| `SpaceXl` | 32 dp |
| `TouchTarget` | 48 dp |
| `ContentMaxWidth` | 840 dp |
| `CompactMaxWidth` | 600 dp |

## 5. Formas, bordas e elevações

`AppShapes` usa a escala padrão do Material 3. Cartões usam `Card`; diálogos usam
`AlertDialog`; campos usam `OutlinedTextField`.

## 6. Componentes

| Componente | Arquivo | Uso |
|---|---|---|
| `AppTopBar` | `component/AppTopBar.kt` | Cabeçalho com título, voltar e ações |
| `ScreenScaffold` | `component/ScreenScaffold.kt` | Estrutura de tela com largura máxima |
| `AppButton` | `component/AppButton.kt` | Ação principal, altura mínima 48 dp |
| `AppCard` | `component/AppCard.kt` | Bloco de conteúdo |
| `AppTextField` | `component/AppTextField.kt` | Entrada de texto |
| `AppDialog` | `component/AppDialog.kt` | Confirmação de ação |
| `LoadingState` | `component/LoadingState.kt` | Carregamento |
| `EmptyState` | `component/EmptyState.kt` | Sem dados |
| `ErrorState` | `component/ErrorState.kt` | Erro com nova tentativa |
| `SuccessState` | `component/SuccessState.kt` | Sucesso |
| `UnavailableState` | `component/UnavailableState.kt` | Recurso indisponível |

## 7. Cabeçalho e navegação

- Toda tela usa `AppTopBar` dentro de `ScreenScaffold`.
- Título à esquerda; voltar à esquerda do título quando existir; ações à direita.
- Celular compacto usa barra inferior. Telas médias e grandes usam trilho lateral.
- Destinos: Painel, Movimentações, Contas, Planejamento e Mais.

## 8. Estados e feedbacks

- `UiState`: Carregando, Conteúdo, Vazio, Erro.
- `FeedbackState`: Sucesso, Indisponibilidade.
- Todo estado tem texto acessível. Erro sempre oferece nova tentativa quando possível.

## 9. Responsividade

- Larguras de referência: 320, 600, 840 e 1280 dp.
- Conteúdo limitado a 840 dp, centralizado em telas maiores.
- Fonte ampliada não pode cortar texto.

## 10. Acessibilidade

- Contraste mínimo de 4,5:1 para texto normal e 3:1 para texto grande.
- Alvos de toque com pelo menos 48 dp.
- Rótulos em componentes interativos.
- Informação nunca depende só de cor.

## 11. Regras para novas telas

1. Consultar este guia antes de criar ou alterar telas.
2. Reutilizar componentes existentes.
3. Incorporar ao catálogo todo componente reutilizável novo.
4. Justificar e obter aprovação para diferenças visuais ou comportamentais.
5. Analisar impacto e obter aprovação antes de mudar padrão global.

## 12. Desvios aprovados

Nenhum desvio registrado até 2026-12-25.
