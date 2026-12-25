<!--
Sync Impact Report
==================
Version change: 1.0.0 → 1.1.0
Bump rationale: MINOR — novo princípio obrigatório de consistência visual e Design
System.
Modified principles: n/a
Added sections:
  - Princípio XIII — Consistência visual e Design System (NON-NEGOTIABLE)
Removed sections: n/a
Deferred TODOs: nenhum
-->

# Minhas Finanças Constitution

## Preâmbulo

Esta Constituição estabelece os princípios obrigatórios para o desenvolvimento, manutenção
e evolução do aplicativo Minhas Finanças.

Todas as implementações, realizadas por desenvolvedores humanos ou agentes de inteligência
artificial, deverão respeitar integralmente estas diretrizes.

A Constituição possui prioridade sobre especificações, planos de implementação e tarefas
individuais.

## Core Principles

### I. Governança e autonomia da IA

- A IA deverá consultar a documentação existente antes de implementar alterações.
- Decisões arquiteturais relevantes exigem aprovação do proprietário.
- É proibido remover funcionalidades existentes sem autorização.
- A IA não deverá implementar funcionalidades fora do escopo aprovado.
- Dúvidas relevantes deverão ser apresentadas antes da implementação.
- Alterações deverão ser mínimas, justificadas e rastreáveis.

### II. Arquitetura e tecnologias

O projeto adotará:

- Android.
- Kotlin.
- Jetpack Compose.
- Material Design 3.
- Arquitetura MVVM.
- Banco de dados Room.
- Separação entre apresentação, domínio e dados.

Novas dependências deverão possuir justificativa técnica e aprovação prévia.

### III. Segurança e privacidade

- Proteção de acesso por PIN e biometria.
- Criptografia dos dados sensíveis.
- Proteção dos comprovantes financeiros.
- Bloqueio automático configurável.
- Proibição de exposição de dados financeiros em logs.
- Nenhum envio de dados pessoais para serviços externos sem autorização.
- Segurança habilitada por padrão.

### IV. Integridade dos dados financeiros

- Valores monetários deverão utilizar representação de precisão adequada, sem erros de
  ponto flutuante.
- Operações financeiras deverão preservar a consistência dos saldos.
- Transferências internas não deverão ser contabilizadas como receitas ou despesas.
- Parcelamentos, recorrências e estornos deverão respeitar as regras financeiras
  aprovadas.
- Exclusões e alterações críticas deverão exigir confirmação.
- Migrações do banco de dados não poderão provocar perda de informações.

### V. Funcionamento offline

- As funcionalidades principais deverão funcionar sem internet.
- O aplicativo não dependerá de serviços externos para operações financeiras.
- Os dados deverão permanecer armazenados localmente.
- Não haverá obrigatoriedade de cadastro ou conta online.

### VI. UX/UI e identidade visual

- Utilização do Material Design 3.
- Identidade visual profissional e consistente.
- Interface responsiva para celulares e tablets.
- Temas claro, escuro e automático.
- Dashboard personalizável.
- Navegação intuitiva.
- Padronização de componentes, espaçamentos, ícones e gráficos.
- Animações discretas, sem prejudicar o desempenho.

### VII. Acessibilidade

- Compatibilidade com TalkBack.
- Contraste adequado.
- Respeito ao tamanho de fonte configurado no Android.
- Áreas de toque adequadas.
- Descrições acessíveis para componentes interativos.
- Informações não poderão depender exclusivamente de cores.

### VIII. Desempenho e estabilidade

- Inicialização rápida.
- Suporte a milhares de lançamentos.
- Consultas eficientes.
- Paginação de listas extensas.
- Consumo controlado de memória e bateria.
- Operações demoradas não deverão bloquear a interface.
- Recuperação segura após falhas.

### IX. Backup e recuperação

- Backup local criptografado.
- Inclusão dos dados financeiros e comprovantes.
- Validação de integridade antes da restauração.
- Confirmação antes de substituir dados existentes.
- Preservação dos dados em atualizações do APK.
- Tratamento seguro de backups inválidos ou corrompidos.

### X. Testes e qualidade

Toda funcionalidade deverá possuir testes proporcionais à sua criticidade.

Serão obrigatórios:

- Testes unitários.
- Testes de integração.
- Testes de banco de dados.
- Testes de cálculos financeiros.
- Testes de interface.
- Testes de acessibilidade.
- Testes de migração.
- Testes de backup e restauração.
- Testes de regressão.

Nenhuma funcionalidade deverá ser considerada concluída sem validação dos critérios de
aceitação.

### XI. Documentação e rastreabilidade

- Manter o Documento Mestre atualizado.
- Manter as SPECs alinhadas ao código.
- Documentar decisões arquiteturais relevantes.
- Atualizar o manual do usuário.
- Manter rastreabilidade entre requisitos, implementação e testes.
- Evitar releituras desnecessárias de arquivos já analisados, preservando a precisão da
  análise.

### XII. Evolução e controle de alterações

- Toda alteração relevante deverá possuir escopo definido.
- Novas funcionalidades deverão seguir o processo Spec Kit.
- Mudanças de arquitetura exigirão aprovação.
- Alterações deverão preservar compatibilidade e dados existentes.
- Não serão permitidas refatorações fora do escopo sem autorização.
- Funcionalidades concluídas deverão permanecer operacionais.

### XIII. Consistência visual e Design System (NON-NEGOTIABLE)

- Todo o aplicativo MUST seguir um único Design System, definido na SPEC 001.
- Cores, tipografia, ícones, espaçamentos, formas, bordas e elevações MUST vir de tokens
  do Design System.
- Nenhuma tela MUST criar identidade visual própria.
- Componentes reutilizáveis MUST ser reutilizados; novos componentes reutilizáveis MUST
  ser incorporados ao Design System.
- Cabeçalhos, navegação, estados de interface e feedbacks MUST seguir padrões únicos.
- Diferenças visuais ou comportamentais MUST ter justificativa funcional e aprovação do
  proprietário.
- Alterações de padrão global MUST ter análise de impacto e aprovação prévia.
- Responsividade e acessibilidade MUST ser preservadas em todos os tamanhos de tela e
  temas.

## Processo Obrigatório de Desenvolvimento

1. Analisar a Constituição e a documentação relevante.
2. Elaborar a especificação.
3. Identificar ambiguidades.
4. Elaborar o plano técnico.
5. Dividir a implementação em tarefas.
6. Implementar conforme o escopo aprovado.
7. Executar os testes.
8. Validar os critérios de aceitação.
9. Atualizar a documentação.
10. Registrar as alterações.

## Governança

Esta Constituição tem prioridade sobre especificações, planos e tarefas. Toda
implementação deverá verificar conformidade com estes princípios.

**Emendas**: alterações nesta Constituição exigem aprovação explícita do proprietário do
projeto. A IA poderá propor alterações, mas não poderá aprová-las autonomamente.

**Controle de versão**: a versão segue versionamento semântico. MAJOR para remoções ou
redefinições incompatíveis de princípios; MINOR para novos princípios ou seções; PATCH para
clarificações e correções que não mudam o sentido.

**Revisão de conformidade**: cada entrega deverá confirmar que os requisitos, a
implementação e os testes permanecem rastreáveis e alinhados a esta Constituição.

**Version**: 1.1.0 | **Ratified**: 2026-12-25 | **Last Amended**: 2026-12-25
