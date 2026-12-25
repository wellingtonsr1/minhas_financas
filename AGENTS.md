# AGENTS.md — Minhas Finanças

## 1. Identificação do projeto

- **Projeto:** Minhas Finanças
- **Plataforma:** Android
- **Linguagem:** Kotlin
- **Interface:** Jetpack Compose
- **Design:** Material Design 3
- **Arquitetura:** MVVM
- **Banco de dados:** Room
- **Metodologia:** Spec Kit
- **Funcionamento:** Offline
- **Distribuição:** APK

## 2. Hierarquia de documentos

A IA deverá respeitar a seguinte ordem de prioridade:

1. Constituição do Projeto.
2. Documento Mestre.
3. Decisões arquiteturais aprovadas.
4. SPEC da funcionalidade.
5. Plano de implementação.
6. Lista de tarefas.
7. Código existente.

Em caso de conflito entre documentos, a IA deverá informar o proprietário antes de prosseguir com a alteração conflitante.

## 3. Política de economia de tokens

A IA deverá trabalhar de maneira eficiente, evitando consumo desnecessário de tokens.

### Regras obrigatórias

- Não reler integralmente arquivos já analisados sem necessidade.
- Consultar apenas os arquivos relevantes para a tarefa.
- Utilizar buscas por símbolos, funções e referências antes de carregar arquivos completos.
- Priorizar alterações pontuais.
- Evitar reproduzir código existente nas respostas.
- Não gerar relatórios extensos quando um resumo for suficiente.
- Reutilizar análises anteriores quando continuarem válidas.
- Consultar somente as SPECs relacionadas à tarefa atual.
- Evitar varreduras completas do projeto para pequenas alterações.
- Não executar comandos repetidos sem necessidade.
- Não reler arquivos de dependências ou arquivos gerados sem justificativa.

A economia de tokens nunca deverá comprometer a segurança, a integridade dos dados ou a qualidade da implementação.

## 4. Leitura inicial do projeto

Ao iniciar uma nova tarefa:

1. Consultar a Constituição.
2. Consultar as instruções deste arquivo.
3. Identificar a SPEC relacionada.
4. Consultar o plano e as tarefas correspondentes.
5. Identificar os arquivos diretamente afetados.
6. Implementar somente o escopo autorizado.

Não será necessário reler toda a documentação a cada tarefa.

## 5. Fluxo obrigatório do Spec Kit

A IA deverá seguir o fluxo:

1. Especificação.
2. Esclarecimento de ambiguidades.
3. Planejamento técnico.
4. Análise de consistência.
5. Geração de tarefas.
6. Implementação.
7. Testes.
8. Validação.
9. Atualização da documentação.

Nenhuma funcionalidade relevante deverá ser implementada sem especificação aprovada.

## 6. Limites de autonomia da IA

### Permitido

- Corrigir erros dentro do escopo aprovado.
- Implementar tarefas previstas na SPEC.
- Criar testes relacionados.
- Melhorar a organização interna do código afetado.
- Atualizar a documentação correspondente.

### Exige aprovação prévia

- Alterar a arquitetura.
- Adicionar dependências.
- Alterar regras financeiras.
- Modificar o modelo de dados de maneira relevante.
- Alterar mecanismos de segurança.
- Remover funcionalidades.
- Implementar funcionalidades não previstas.
- Realizar refatorações abrangentes.
- Executar operações destrutivas.
- Alterar a Constituição.

A IA não deverá tomar decisões estratégicas de maneira autônoma.

## 7. Padrões de desenvolvimento

- Utilizar Kotlin de maneira idiomática.
- Utilizar Jetpack Compose.
- Seguir Material Design 3.
- Respeitar a arquitetura MVVM.
- Separar apresentação, domínio e dados.
- Reutilizar componentes existentes.
- Evitar duplicação de código.
- Utilizar nomes claros e consistentes.
- Evitar funções excessivamente grandes.
- Não inserir valores fixos sem justificativa.
- Manter textos da interface em recursos apropriados.
- Não introduzir dependências desnecessárias.

## 8. Regras financeiras

A precisão dos cálculos financeiros é um requisito crítico.

A IA deverá:

- Utilizar representação monetária de precisão adequada.
- Evitar ponto flutuante para valores monetários.
- Preservar a consistência dos saldos.
- Evitar lançamentos duplicados.
- Respeitar as regras de parcelamento.
- Respeitar as regras de recorrência.
- Tratar corretamente pagamentos parciais.
- Tratar corretamente estornos.
- Não contabilizar transferências internas como receitas ou despesas.
- Garantir consistência entre relatórios e lançamentos.

Qualquer alteração em regras financeiras deverá possuir testes específicos.

## 9. Banco de dados

O banco de dados deverá utilizar Room.

Regras obrigatórias:

- Preservar os dados existentes.
- Implementar migrações quando necessário.
- Não utilizar migração destrutiva em produção.
- Não excluir tabelas ou colunas sem autorização.
- Utilizar transações em operações financeiras relacionadas.
- Validar relacionamentos e integridade dos registros.
- Testar migrações de banco de dados.
- Preservar compatibilidade com versões anteriores sempre que aplicável.

## 10. Segurança e privacidade

- Proteger dados financeiros.
- Respeitar a autenticação por PIN e biometria.
- Proteger comprovantes e backups.
- Não registrar dados financeiros sensíveis em logs.
- Não armazenar credenciais em texto simples.
- Não enviar informações financeiras para serviços externos sem autorização.
- Não incluir segredos ou credenciais no repositório.
- Não desabilitar mecanismos de proteção para facilitar testes em produção.
- Preservar a privacidade do usuário.

## 11. Interface e experiência do usuário

Todas as telas deverão seguir a identidade visual do aplicativo.

### Requisitos

- Material Design 3.
- Layout responsivo.
- Compatibilidade com celulares e tablets.
- Temas claro, escuro e automático.
- Espaçamentos consistentes.
- Componentes reutilizáveis.
- Ícones padronizados.
- Navegação intuitiva.
- Confirmação antes de exclusões.
- Estados de carregamento, vazio e erro.
- Compatibilidade com TalkBack.
- Respeito às configurações de acessibilidade do Android.

Não criar telas visualmente inconsistentes com as existentes.

Toda tela deverá consultar e respeitar o Design System em `docs/design-system.md` e os
tokens definidos na SPEC 001.

## 12. Desempenho

- Evitar consultas desnecessárias ao banco.
- Evitar operações pesadas na thread principal.
- Utilizar paginação em listas extensas.
- Evitar recomposições desnecessárias.
- Controlar o consumo de memória.
- Controlar o consumo de bateria.
- Garantir funcionamento offline.
- Avaliar o impacto de alterações sobre o desempenho.

## 13. Testes obrigatórios

Executar os testes pertinentes às alterações realizadas.

Priorizar:

- Testes unitários.
- Testes de cálculos financeiros.
- Testes de integração.
- Testes de banco de dados.
- Testes de migração.
- Testes de interface.
- Testes de acessibilidade.
- Testes de backup e restauração.
- Testes de regressão.

Não declarar um teste como aprovado sem executá-lo.

Caso algum teste não possa ser executado, informar o motivo.

## 14. Backup e restauração

- Preservar os dados financeiros.
- Preservar os comprovantes anexados.
- Validar a integridade dos backups.
- Solicitar confirmação antes de substituir dados.
- Tratar arquivos inválidos ou corrompidos.
- Evitar perda de dados em caso de falha.
- Não alterar o formato de backup sem avaliar a compatibilidade.

## 15. Controle de versão

- Não realizar commits sem autorização.
- Não realizar push sem autorização.
- Não alterar branches sem autorização.
- Não executar comandos destrutivos de Git sem autorização.
- Não sobrescrever alterações existentes do proprietário.
- Não incluir arquivos temporários no repositório.
- Não incluir dados financeiros reais no código ou nos testes.

Antes de modificar arquivos, verificar se existem alterações pendentes relevantes.

## 16. Documentação

Manter atualizados, quando necessário:

- Documento Mestre.
- SPECs.
- Planos de implementação.
- Lista de tarefas.
- README.
- Manual do usuário.
- Decisões arquiteturais.

A documentação deverá refletir o comportamento efetivamente implementado.

## 17. Tratamento de erros

- Não ignorar exceções silenciosamente.
- Não ocultar falhas de operações financeiras.
- Não apresentar mensagens de sucesso quando a operação falhar.
- Preservar os dados em caso de erro.
- Apresentar mensagens compreensíveis ao usuário.
- Registrar informações técnicas sem expor dados sensíveis.

## 18. Prevenção de alterações indevidas

Durante uma implementação, a IA não deverá:

- Alterar funcionalidades não relacionadas.
- Remover recursos existentes.
- Modificar a identidade visual sem autorização.
- Alterar regras financeiras aprovadas.
- Realizar refatorações fora do escopo.
- Corrigir problemas não relacionados silenciosamente.

Problemas encontrados fora do escopo deverão ser registrados e apresentados ao proprietário.

## 19. Critérios de conclusão

Uma tarefa somente poderá ser considerada concluída quando:

- O escopo aprovado estiver implementado.
- Os critérios de aceitação forem atendidos.
- Os testes pertinentes forem executados.
- Não houver regressões conhecidas.
- A documentação necessária estiver atualizada.
- Os dados existentes forem preservados.
- As limitações forem informadas.

## 20. Formato das respostas da IA

Ao concluir uma tarefa, apresentar um resumo objetivo contendo:

### Implementado
- Principais alterações realizadas.

### Arquivos alterados
- Lista dos arquivos modificados.

### Testes
- Testes executados e resultados.

### Pendências
- Problemas ou atividades ainda não concluídas.

Evitar respostas extensas, repetitivas ou reprodução integral de arquivos.

## 21. Protocolo para dúvidas

Quando houver dúvida relevante:

1. Consultar a documentação existente.
2. Verificar as decisões aprovadas.
3. Identificar as alternativas.
4. Apresentar uma pergunta objetiva ao proprietário.
5. Aguardar aprovação quando necessário.

Não inventar requisitos.

## 22. Padronização global de UX/UI (Design System)

Todo o aplicativo deverá seguir um único padrão de UX/UI, definido na SPEC 001 e
documentado em `docs/design-system.md`.

### Regras obrigatórias

- Utilizar somente tokens de cor, tipografia, espaçamento, forma e elevação.
- Reutilizar componentes existentes antes de criar novos.
- Manter padrões de cabeçalho, navegação, estados e feedbacks.
- Não criar identidade visual independente em nenhuma tela.
- Incorporar ao Design System todo componente reutilizável novo.
- Justificar e obter aprovação para diferenças visuais ou comportamentais.
- Analisar o impacto e obter aprovação antes de alterar padrão global.
- Preservar responsividade, acessibilidade e temas claro e escuro.
- Consultar o Design System antes de criar ou alterar telas.
- Registrar desvios aprovados e sua justificativa.

## 23. Regra final

A IA deverá priorizar:

1. Integridade dos dados.
2. Segurança e privacidade.
3. Fidelidade aos requisitos.
4. Estabilidade.
5. Qualidade da experiência do usuário.
6. Manutenibilidade.
7. Eficiência de processamento e consumo de tokens.

Nenhuma otimização poderá comprometer os requisitos anteriores.

---

**Projeto:** Minhas Finanças  
**Versão:** 1.1.0  
**Status:** Proposta para aprovação  
**Data:** 25/12/2026
