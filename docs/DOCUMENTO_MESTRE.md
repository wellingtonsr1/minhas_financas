# Documento Mestre — Minhas Finanças

**Versão:** 1.1.0  
**Status:** Aprovado para planejamento  
**Plataforma:** Android  
**Idioma inicial:** Português do Brasil  
**Metodologia:** Spec-Driven Development (Spec Kit)  
**Arquitetura:** Offline-first  
**Distribuição:** APK Android  

---

## 1. Visão do projeto

O Minhas Finanças é um aplicativo completo de gestão financeira pessoal, desenvolvido para centralizar o controle de receitas, despesas, contas, cartões de crédito, dívidas, investimentos patrimoniais, metas e planejamento financeiro.

O aplicativo deverá proporcionar uma visão clara da situação financeira atual e futura do usuário, facilitando a tomada de decisões e promovendo uma organização financeira contínua.

O sistema deverá funcionar prioritariamente de forma local, sem depender de conexão com a internet para suas funcionalidades principais.

## 2. Objetivos

### 2.1. Objetivo geral

Desenvolver um aplicativo Android completo, seguro, intuitivo e confiável para gerenciamento das finanças pessoais.

### 2.2. Objetivos específicos

- Centralizar informações financeiras.
- Controlar receitas e despesas.
- Gerenciar múltiplas contas.
- Controlar cartões de crédito e faturas.
- Acompanhar dívidas e financiamentos.
- Planejar gastos mensais.
- Criar e acompanhar metas financeiras.
- Gerenciar reserva de emergência.
- Acompanhar a evolução patrimonial.
- Identificar cobranças recorrentes.
- Importar e conciliar movimentações bancárias.
- Gerar relatórios financeiros.
- Projetar saldos futuros.
- Preservar a privacidade dos dados.
- Funcionar sem conexão com a internet.

## 3. Público-alvo

O aplicativo será destinado a pessoas que desejam controlar suas finanças pessoais, desde usuários iniciantes até usuários com necessidades mais completas de planejamento financeiro.

A interface deverá equilibrar simplicidade, organização e profundidade funcional.

## 4. Princípios fundamentais

1. Privacidade por padrão.
2. Funcionamento offline-first.
3. Segurança dos dados financeiros.
4. Facilidade de utilização.
5. Consistência visual.
6. Integridade das informações.
7. Rastreabilidade das movimentações.
8. Acessibilidade.
9. Desempenho.
10. Evolução modular.
11. Compatibilidade com smartphones e tablets.
12. Ausência de dependência obrigatória de serviços externos.

## 5. Escopo funcional

### 5.1. Dashboard financeiro

O painel principal deverá apresentar uma visão consolidada da situação financeira.

Funcionalidades:

- Saldo total disponível.
- Receitas do período.
- Despesas do período.
- Resultado financeiro.
- Contas a pagar.
- Contas a receber.
- Faturas abertas.
- Gastos por categoria.
- Evolução financeira.
- Projeção de saldo.
- Metas financeiras.
- Alertas financeiros.
- Acesso rápido aos principais recursos.
- Personalização dos indicadores exibidos.

O painel deverá permitir a seleção do período de referência.

### 5.2. Contas financeiras

Permitir o gerenciamento de múltiplas contas.

Tipos:

- Conta corrente.
- Conta poupança.
- Carteira digital.
- Dinheiro em espécie.
- Conta de investimento.
- Outros tipos personalizados.

Cada conta deverá possuir:

- Nome.
- Instituição.
- Tipo.
- Saldo inicial.
- Data de referência.
- Cor.
- Ícone.
- Status.
- Histórico de movimentações.

Contas arquivadas deverão preservar seus registros históricos.

### 5.3. Transferências entre contas

Permitir transferências internas entre contas cadastradas.

Regras:

- Informar conta de origem.
- Informar conta de destino.
- Informar valor e data.
- Permitir descrição.
- Atualizar os saldos envolvidos.
- Impedir transferência para a mesma conta.
- Manter vínculo entre as movimentações.

Transferências internas não deverão ser contabilizadas como receitas ou despesas no resultado financeiro consolidado.

### 5.4. Categorias e subcategorias

Permitir a organização das movimentações financeiras.

Funcionalidades:

- Categorias de receitas.
- Categorias de despesas.
- Subcategorias.
- Personalização de nomes.
- Personalização de cores.
- Personalização de ícones.
- Ativação e arquivamento.
- Preservação do histórico.

Categorias utilizadas em movimentações não deverão ser excluídas de maneira que comprometa os registros existentes.

### 5.5. Receitas e despesas

Permitir o gerenciamento completo das movimentações financeiras.

Dados principais:

- Descrição.
- Valor.
- Tipo.
- Categoria.
- Subcategoria.
- Conta.
- Data de competência.
- Data de pagamento ou recebimento.
- Status.
- Observações.
- Anexos.
- Forma de pagamento.

Status previstos:

- Previsto.
- Pendente.
- Pago.
- Recebido.
- Cancelado.

O sistema deverá diferenciar valores previstos de valores efetivamente realizados.

### 5.6. Lançamentos parcelados

Permitir o registro de receitas e despesas parceladas.

Funcionalidades:

- Quantidade de parcelas.
- Valor total.
- Distribuição dos valores.
- Datas de vencimento.
- Identificação das parcelas.
- Acompanhamento individual.
- Antecipação de parcelas.
- Cancelamento controlado.
- Histórico.

Eventuais diferenças de arredondamento deverão ser distribuídas de forma que a soma das parcelas corresponda ao valor total.

### 5.7. Lançamentos recorrentes

Permitir a criação de movimentações recorrentes.

Periodicidades:

- Diária.
- Semanal.
- Mensal.
- Anual.

Funcionalidades:

- Recorrência com valor fixo.
- Recorrência com valor variável.
- Data inicial.
- Data final opcional.
- Pausar recorrência.
- Reativar recorrência.
- Encerrar recorrência.
- Editar ocorrência individual.
- Editar ocorrências futuras.
- Preservar movimentações já realizadas.

O sistema deverá evitar a geração duplicada de ocorrências.

### 5.8. Cartões de crédito

Permitir o gerenciamento de múltiplos cartões.

Dados:

- Nome do cartão.
- Instituição.
- Limite total.
- Limite utilizado.
- Limite disponível.
- Dia de fechamento.
- Dia de vencimento.
- Conta de pagamento.
- Cor.
- Status.

Funcionalidades:

- Registro de compras.
- Compras parceladas.
- Controle de faturas.
- Pagamento integral.
- Pagamento parcial.
- Estornos.
- Créditos.
- Histórico de faturas.
- Acompanhamento do limite.

O pagamento da fatura não deverá duplicar as despesas já registradas nas compras.

### 5.9. Orçamentos financeiros

Permitir a definição de limites de gastos por período e categoria.

Funcionalidades:

- Orçamento mensal.
- Limite por categoria.
- Valor planejado.
- Valor realizado.
- Saldo disponível.
- Percentual utilizado.
- Alertas de proximidade do limite.
- Identificação de orçamento excedido.
- Histórico mensal.

### 5.10. Metas financeiras

Permitir o acompanhamento de objetivos financeiros.

Exemplos:

- Viagem.
- Compra de veículo.
- Compra de imóvel.
- Curso.
- Quitação de dívida.
- Outros objetivos.

Dados:

- Nome.
- Descrição.
- Valor desejado.
- Valor acumulado.
- Data de início.
- Data prevista.
- Percentual concluído.
- Status.

Funcionalidades:

- Registrar aportes.
- Registrar retiradas.
- Acompanhar evolução.
- Consultar histórico.
- Alterar objetivo.
- Concluir ou arquivar meta.

### 5.11. Reserva de emergência

Módulo dedicado ao planejamento e acompanhamento da reserva financeira.

Funcionalidades:

- Definição de despesas mensais de referência.
- Definição de quantidade de meses de cobertura.
- Cálculo do valor-alvo.
- Saldo acumulado.
- Registro de aportes.
- Registro de retiradas.
- Histórico.
- Percentual atingido.
- Cobertura financeira atual.
- Projeção de conclusão.

O sistema deverá evitar a contabilização duplicada dos valores da reserva no patrimônio consolidado.

### 5.12. Dívidas e financiamentos

Permitir o acompanhamento completo de compromissos financeiros.

Tipos:

- Empréstimos.
- Financiamentos.
- Dívidas pessoais.
- Parcelamentos.
- Outros compromissos.

Dados:

- Credor.
- Valor original.
- Saldo devedor.
- Taxa de juros.
- Quantidade de parcelas.
- Valor das parcelas.
- Vencimentos.
- Tarifas.
- Amortizações.
- Status.

Funcionalidades:

- Registro de pagamentos.
- Amortização.
- Simulação de quitação.
- Acompanhamento do saldo devedor.
- Histórico.
- Indicadores de comprometimento de renda.

As simulações deverão informar as premissas utilizadas e não alterar os registros reais sem confirmação.

### 5.13. Patrimônio

Controle patrimonial básico.

Permitir o cadastro de bens e ativos.

Dados:

- Nome.
- Categoria.
- Data de aquisição.
- Valor de aquisição.
- Valor atual estimado.
- Observações.
- Status.

Indicadores:

- Patrimônio total.
- Valor de aquisição consolidado.
- Valor atual consolidado.
- Variação patrimonial.

O módulo não será destinado à execução de operações de investimento.

### 5.14. Assinaturas e serviços recorrentes

Controle básico de assinaturas.

Dados:

- Nome do serviço.
- Valor.
- Periodicidade.
- Data de cobrança.
- Categoria.
- Forma de pagamento.
- Status.

Funcionalidades:

- Cadastro.
- Alteração.
- Pausa.
- Cancelamento.
- Histórico.
- Visualização do custo mensal consolidado.

### 5.15. Importação bancária

Permitir a importação de movimentações financeiras por arquivos.

Formatos iniciais:

- OFX.
- CSV.

Funcionalidades:

- Seleção do arquivo.
- Pré-visualização.
- Identificação da conta.
- Validação dos registros.
- Identificação de possíveis duplicidades.
- Sugestão de categorias.
- Confirmação antes da importação.
- Relatório do resultado.

Nenhuma importação deverá modificar os dados financeiros silenciosamente.

### 5.16. Conciliação financeira

Permitir a comparação entre movimentações cadastradas e movimentações importadas.

Critérios de comparação:

- Valor.
- Data.
- Descrição.
- Conta.
- Histórico.

Funcionalidades:

- Sugestões de correspondência.
- Confirmação manual.
- Rejeição de sugestões.
- Identificação de divergências.
- Identificação de duplicidades.
- Comparação de saldos.
- Histórico de conciliação.

### 5.17. Calendário financeiro

Disponibilizar visualização temporal das movimentações.

Visualizações:

- Mensal.
- Semanal.

Informações:

- Contas a pagar.
- Contas a receber.
- Vencimentos.
- Faturas.
- Parcelas.
- Recorrências.
- Compromissos financeiros.

O calendário deverá permitir acesso aos detalhes das movimentações.

### 5.18. Planejamento e projeções

Permitir a análise financeira futura.

Horizontes:

- 3 meses.
- 6 meses.
- 12 meses.

Indicadores:

- Saldo projetado.
- Receitas previstas.
- Despesas previstas.
- Compromissos futuros.
- Parcelas futuras.
- Comprometimento de renda.
- Meses com saldo negativo.

As projeções deverão distinguir dados realizados de estimativas.

### 5.19. Relatórios financeiros

Disponibilizar relatórios com filtros e exportação.

Relatórios previstos:

- Receitas por período.
- Despesas por período.
- Gastos por categoria.
- Evolução dos saldos.
- Resultado financeiro.
- Movimentações por conta.
- Utilização dos cartões.
- Evolução das dívidas.
- Orçamentos.
- Metas financeiras.
- Reserva de emergência.
- Patrimônio.
- Assinaturas.
- Projeções financeiras.

Formatos de exportação:

- PDF.
- Excel.
- CSV.

Os relatórios deverão respeitar os filtros selecionados e apresentar totais consistentes.

### 5.20. Pesquisa e filtros

Permitir pesquisa em tempo real nas principais listagens.

Filtros:

- Período.
- Conta.
- Categoria.
- Subcategoria.
- Tipo de movimentação.
- Status.
- Cartão.
- Faixa de valores.

A pesquisa deverá atualizar os resultados durante a digitação.

### 5.21. Notificações

Permitir notificações financeiras configuráveis.

Eventos:

- Contas próximas do vencimento.
- Contas vencidas.
- Faturas próximas do vencimento.
- Receitas previstas.
- Limites de orçamento.
- Metas financeiras.
- Compromissos recorrentes.

O usuário deverá controlar os tipos de notificações e a antecedência dos avisos.

### 5.22. Anexos

Permitir a associação de documentos às movimentações financeiras.

Formatos iniciais:

- Imagens.
- PDF.

Origem:

- Câmera.
- Galeria.
- Arquivos locais.

Os anexos deverão possuir proteção adequada e ser considerados na estratégia de backup.

### 5.23. Configurações

Disponibilizar configurações gerais:

- Aparência.
- Tema claro.
- Tema escuro.
- Moeda.
- Formato de datas.
- Início do mês financeiro.
- Notificações.
- Segurança.
- Backup.
- Preferências de relatórios.
- Personalização do painel.

A moeda padrão será o Real brasileiro (BRL).

### 5.24. Backup e restauração

Permitir a criação e restauração de backups locais protegidos.

O backup deverá contemplar:

- Contas.
- Categorias.
- Movimentações.
- Cartões.
- Faturas.
- Parcelamentos.
- Recorrências.
- Orçamentos.
- Metas.
- Dívidas.
- Patrimônio.
- Reserva de emergência.
- Configurações.
- Anexos.

A restauração deverá validar a integridade e a compatibilidade dos dados antes de qualquer alteração.

Operações que substituam dados existentes deverão exigir confirmação explícita.

---

## 6. Regras de negócio gerais

### RN-001 — Precisão monetária

Valores financeiros deverão utilizar representação decimal exata, evitando erros de arredondamento.

### RN-002 — Integridade dos saldos

Os saldos deverão ser consistentes com as movimentações efetivamente realizadas.

### RN-003 — Prevenção de duplicidade

O sistema deverá impedir ou sinalizar movimentações potencialmente duplicadas.

### RN-004 — Histórico financeiro

Alterações relevantes deverão preservar a rastreabilidade das informações.

### RN-005 — Exclusões

Exclusões de registros financeiros deverão exigir confirmação e respeitar os vínculos existentes.

### RN-006 — Transferências internas

Transferências não representam receitas ou despesas no resultado consolidado.

### RN-007 — Cartões de crédito

Compras e pagamentos de faturas não poderão gerar contabilização duplicada de despesas.

### RN-008 — Competência e realização

O sistema deverá diferenciar a data de competência da data de pagamento ou recebimento.

### RN-009 — Recorrências

Ocorrências recorrentes deverão ser geradas sem duplicidade.

### RN-010 — Parcelamentos

A soma das parcelas deverá corresponder ao valor total da operação.

### RN-011 — Arquivamento

Entidades utilizadas historicamente deverão ser arquivadas quando a exclusão comprometer a integridade financeira.

### RN-012 — Projeções

Valores projetados não deverão alterar os saldos realizados.

### RN-013 — Importação

Importações deverão ser validadas e confirmadas antes da gravação definitiva.

### RN-014 — Período financeiro

Os relatórios deverão respeitar a configuração do início do mês financeiro.

### RN-015 — Operações críticas

Operações destrutivas ou de alto impacto deverão exigir confirmação explícita.

---

## 7. Arquitetura tecnológica

### 7.1. Tecnologias principais

- Kotlin.
- Android nativo.
- Jetpack Compose.
- Material Design 3.
- MVVM.
- Room Database.
- Coroutines.
- Flow.
- Injeção de dependências.
- Arquitetura modular.
- Persistência local.

### 7.2. Organização arquitetural

A arquitetura deverá separar responsabilidades entre:

- Apresentação.
- Domínio.
- Dados.
- Infraestrutura.
- Componentes compartilhados.

### 7.3. Camada de apresentação

Responsável por:

- Telas.
- Componentes visuais.
- Navegação.
- Estados de interface.
- Interações.
- Acessibilidade.

### 7.4. Camada de domínio

Responsável por:

- Regras de negócio.
- Casos de uso.
- Cálculos financeiros.
- Validações.
- Processamento de operações.

### 7.5. Camada de dados

Responsável por:

- Persistência.
- Repositórios.
- Banco de dados.
- Importação.
- Exportação.
- Backup.
- Restauração.

### 7.6. Diretrizes arquiteturais

- Baixo acoplamento.
- Alta coesão.
- Responsabilidades bem definidas.
- Componentes reutilizáveis.
- Testabilidade.
- Evolução incremental.
- Ausência de regras financeiras críticas diretamente nas telas.

---

## 8. Modelo de dados conceitual

Entidades principais:

| Entidade | Finalidade |
|---|---|
| Conta | Contas financeiras |
| Categoria | Classificação financeira |
| Subcategoria | Classificação detalhada |
| Movimentação | Receitas e despesas |
| Transferência | Transferências internas |
| Parcelamento | Controle de parcelas |
| Recorrência | Regras de repetição |
| Cartão | Cartões de crédito |
| Fatura | Faturas de cartões |
| Compra | Compras no cartão |
| Orçamento | Limites de gastos |
| Meta | Objetivos financeiros |
| Aporte | Movimentações de metas |
| Reserva | Reserva de emergência |
| Dívida | Compromissos financeiros |
| Pagamento | Pagamentos de dívidas |
| Patrimônio | Bens e ativos |
| Assinatura | Serviços recorrentes |
| Importação | Controle de importações |
| Conciliação | Correspondência bancária |
| Anexo | Documentos associados |
| Configuração | Preferências |
| Histórico | Rastreabilidade |

O modelo físico definitivo deverá ser detalhado nas respectivas SPECs.

---

## 9. Segurança e privacidade

### 9.1. Proteção de dados

Os dados financeiros deverão permanecer protegidos contra acesso não autorizado.

### 9.2. Controle de acesso

Disponibilizar:

- Acesso livre configurável.
- PIN.
- Senha.
- Biometria, quando disponível.
- Bloqueio automático.
- Tempo de inatividade configurável.

### 9.3. Proteção local

- Proteção dos dados financeiros armazenados.
- Proteção dos anexos.
- Proteção dos backups.
- Restrição de exposição de informações sensíveis.
- Tratamento seguro de credenciais.
- Proteção de informações exibidas em notificações.

### 9.4. Privacidade

- Não exigir cadastro obrigatório.
- Não compartilhar dados financeiros sem autorização.
- Não transmitir informações financeiras para serviços externos sem consentimento.
- Não registrar informações financeiras sensíveis em logs técnicos.
- Permitir controle sobre exportações e backups.

### 9.5. Segurança das operações

Operações críticas deverão possuir validações, confirmações e tratamento adequado de falhas.

---

## 10. Experiência do usuário — UX/UI

### 10.1. Identidade visual

Utilizar Material Design 3 como referência principal.

A interface deverá ser:

- Moderna.
- Limpa.
- Profissional.
- Consistente.
- Intuitiva.
- Responsiva.

### 10.2. Temas

- Claro.
- Escuro.
- Seguir configuração do sistema.

### 10.3. Navegação principal

A navegação deverá priorizar o acesso rápido aos módulos mais utilizados.

Estrutura proposta:

- Painel.
- Movimentações.
- Contas.
- Planejamento.
- Mais.

### 10.4. Cadastro rápido

Disponibilizar acesso rápido para:

- Nova receita.
- Nova despesa.
- Nova transferência.

### 10.5. Componentes visuais

Padronizar:

- Botões.
- Cartões.
- Campos.
- Cabeçalhos.
- Diálogos.
- Filtros.
- Indicadores.
- Gráficos.
- Mensagens.
- Estados vazios.

### 10.6. Responsividade

O aplicativo deverá adaptar-se a:

- Smartphones compactos.
- Smartphones convencionais.
- Smartphones grandes.
- Tablets.
- Orientação retrato.
- Orientação paisagem.

### 10.7. Acessibilidade

- Compatibilidade com TalkBack.
- Contraste adequado.
- Suporte à ampliação de fontes.
- Áreas de toque adequadas.
- Descrições acessíveis.
- Navegação por teclado.
- Informações não dependentes exclusivamente de cores.

### 10.8. Design System e padronização global

Todo o aplicativo deverá seguir um único Design System, definido na SPEC 001.

O Design System deverá incluir:

- Design tokens.
- Paleta de cores clara e escura.
- Tipografia.
- Escala de espaçamentos.
- Formas, bordas e elevações.
- Componentes reutilizáveis.
- Padrões de cabeçalho e navegação.
- Estados e feedbacks.
- Diretrizes de responsividade e acessibilidade.

Regras para todas as SPECs:

- Toda SPEC deverá consultar e respeitar o Design System.
- Nenhuma tela deverá criar identidade visual independente.
- Componentes existentes deverão ser reutilizados antes de criar novos.
- Novos componentes reutilizáveis deverão ser incorporados ao Design System.
- Diferenças visuais ou comportamentais exigirão justificativa funcional e aprovação.
- Alterações de padrão global exigirão análise de impacto e aprovação.

---

## 11. Requisitos não funcionais

### RNF-001 — Desempenho

O aplicativo deverá permanecer responsivo com milhares de movimentações.

### RNF-002 — Disponibilidade offline

As funcionalidades principais deverão operar sem internet.

### RNF-003 — Confiabilidade

Falhas inesperadas não deverão comprometer a integridade dos dados.

### RNF-004 — Manutenibilidade

O código deverá seguir padrões consistentes e possuir responsabilidades bem definidas.

### RNF-005 — Escalabilidade

A arquitetura deverá permitir novos módulos sem reconstrução completa do sistema.

### RNF-006 — Compatibilidade

O aplicativo deverá suportar smartphones e tablets Android dentro da faixa de versões definida na SPEC de fundação.

### RNF-007 — Usabilidade

As operações frequentes deverão exigir o menor número razoável de interações.

### RNF-008 — Integridade

Operações financeiras compostas deverão ser processadas de maneira consistente.

### RNF-009 — Migração

Atualizações do aplicativo deverão preservar os dados existentes.

### RNF-010 — Observabilidade

O aplicativo deverá possuir diagnóstico técnico local sem exposição de dados financeiros sensíveis.

### RNF-011 — Consistência de UX/UI

Todo o aplicativo deverá seguir um único Design System, com tokens, componentes,
cabeçalhos, navegação, estados e feedbacks padronizados. Nenhuma tela poderá criar
identidade visual independente. Diferenças e alterações de padrão global exigirão
justificativa e aprovação.

---

## 12. Estratégia de testes

### 12.1. Testes unitários

Cobertura das regras de negócio, cálculos e validações.

### 12.2. Testes de integração

Validação da comunicação entre:

- Banco de dados.
- Repositórios.
- Casos de uso.
- Importação.
- Exportação.
- Backup.

### 12.3. Testes de interface

Validação de:

- Navegação.
- Formulários.
- Responsividade.
- Estados visuais.
- Acessibilidade.
- Fluxos principais.

### 12.4. Testes financeiros

Validar especialmente:

- Saldos.
- Transferências.
- Parcelamentos.
- Recorrências.
- Faturas.
- Estornos.
- Amortizações.
- Projeções.
- Arredondamentos.

### 12.5. Testes de recuperação

Validar:

- Interrupções inesperadas.
- Falhas durante gravações.
- Restauração de backup.
- Migrações.
- Arquivos inválidos.

### 12.6. Testes de desempenho

Validar o comportamento com grandes volumes de registros.

---

## 13. Organização das SPECs

A implementação deverá seguir o Spec Kit, com especificações independentes, rastreáveis e incrementais.

| SPEC | Módulo |
|---|---|
| 001 | Fundação do aplicativo |
| 002 | Contas financeiras e transferências |
| 003 | Categorias e subcategorias |
| 004 | Receitas, despesas e recorrências |
| 005 | Cartões de crédito e faturas |
| 006 | Orçamentos financeiros |
| 007 | Metas financeiras |
| 008 | Dívidas e financiamentos |
| 009 | Patrimônio |
| 010 | Reserva de emergência |
| 011 | Calendário financeiro |
| 012 | Importação e conciliação |
| 013 | Planejamento e projeções |
| 014 | Relatórios financeiros |
| 015 | Segurança e backup |
| 016 | Configurações |
| 017 | UX, acessibilidade e refinamento |

Assinaturas, notificações, anexos e funcionalidades do painel deverão ser distribuídos nas SPECs correspondentes, conforme análise de dependências.

A ordem poderá ser ajustada mediante aprovação, sem alteração silenciosa do escopo.

---

## 14. Fases de desenvolvimento

### Fase 1 — Fundação

- Estrutura do projeto.
- Arquitetura.
- Banco de dados.
- Identidade visual.
- Navegação.
- Componentes compartilhados.
- Infraestrutura de testes.

### Fase 2 — Núcleo financeiro

- Contas.
- Categorias.
- Movimentações.
- Transferências.
- Parcelamentos.
- Recorrências.
- Cartões.

### Fase 3 — Gestão financeira

- Orçamentos.
- Metas.
- Dívidas.
- Patrimônio.
- Reserva de emergência.
- Assinaturas.

### Fase 4 — Planejamento e inteligência financeira

- Calendário.
- Importação.
- Conciliação.
- Projeções.
- Relatórios.
- Indicadores.

### Fase 5 — Proteção e consolidação

- Segurança.
- Backup.
- Restauração.
- Configurações.
- Acessibilidade.
- Otimização.
- Validação completa.

---

## 15. Critérios gerais de aceitação

Uma funcionalidade somente poderá ser considerada concluída quando:

- Atender aos requisitos aprovados.
- Respeitar a Constituição do projeto.
- Possuir regras de negócio validadas.
- Possuir testes adequados.
- Tratar erros e exceções.
- Preservar a integridade dos dados.
- Funcionar offline quando aplicável.
- Respeitar a identidade visual.
- Ser responsiva.
- Ser acessível.
- Possuir documentação atualizada.
- Não introduzir regressões conhecidas.

---

## 16. Gestão de alterações

Toda alteração significativa deverá ser analisada antes da implementação.

Alterações que envolvam:

- Arquitetura.
- Banco de dados.
- Segurança.
- Dependências.
- Regras financeiras.
- Distribuição.
- Custos.
- Novas integrações.
- Mudanças de escopo.

Deverão receber aprovação explícita.

Decisões arquiteturais relevantes deverão ser registradas em ADRs.

---

## 17. Governança dos agentes de IA

Os agentes deverão:

1. Ler a Constituição do projeto.
2. Consultar este Documento Mestre.
3. Consultar a SPEC correspondente.
4. Respeitar o arquivo AGENTS.md.
5. Analisar o código existente antes de modificar.
6. Evitar alterações fora do escopo.
7. Preservar funcionalidades existentes.
8. Não realizar migrações destrutivas.
9. Não adicionar dependências sem justificativa.
10. Executar os testes pertinentes.
11. Atualizar a documentação.
12. Solicitar aprovação para decisões relevantes.
13. Não realizar commits ou pushes sem autorização.

---

## 18. Economia de tokens

Os agentes deverão utilizar o contexto de maneira eficiente.

Diretrizes:

- Evitar reler arquivos sem necessidade.
- Priorizar arquivos relacionados à tarefa.
- Reutilizar análises já disponíveis.
- Evitar duplicação de documentação.
- Não gerar relatórios extensos sem necessidade.
- Não realizar refatorações fora do escopo.
- Manter respostas objetivas.
- Preservar a qualidade técnica e a segurança.

A economia de tokens não deverá justificar a omissão de validações essenciais.

---

## 19. Documentação obrigatória

O projeto deverá manter:

- README.md.
- AGENTS.md.
- Documento Mestre.
- Constituição.
- SPECs.
- Planos de implementação.
- Tarefas.
- ADRs.
- Documentação técnica.
- Manual do usuário.
- Histórico de versões.

A documentação deverá permanecer sincronizada com a implementação.

---

## 20. Estrutura inicial do projeto

```text
Minhas-Financas/
├── .specify/
│   └── memory/
│       └── constitution.md
├── docs/
│   ├── DOCUMENTO_MESTRE.md
│   ├── design-system.md
│   ├── arquitetura/
│   ├── adr/
│   └── manual/
├── specs/
├── app/
├── core/
├── feature/
├── AGENTS.md
├── README.md
└── .gitignore
```

A estrutura definitiva dos módulos deverá ser validada na SPEC 001.

---

## 21. Fora do escopo inicial

Não fazem parte do escopo inicial:

- Integração bancária automática via Open Finance.
- Movimentação bancária real.
- Pagamentos bancários pelo aplicativo.
- Transferências bancárias reais.
- Operações em bolsa de valores.
- Recomendações automatizadas de investimentos.
- Gestão financeira empresarial.
- Emissão fiscal.
- Cadastro obrigatório em servidor.
- Sincronização obrigatória em nuvem.
- Dependência de serviços externos para funcionamento básico.

Essas funcionalidades poderão ser avaliadas futuramente mediante aprovação.

---

## 22. Critérios de conclusão do projeto

O projeto será considerado funcionalmente completo quando:

- Todos os módulos aprovados estiverem implementados.
- As regras financeiras estiverem validadas.
- Os testes críticos estiverem aprovados.
- O backup e a restauração estiverem funcionais.
- Os dados estiverem protegidos.
- O aplicativo funcionar offline.
- A interface estiver adequada a smartphones e tablets.
- A documentação estiver atualizada.
- O APK de distribuição estiver validado.

---

## 23. Controle de versões

| Versão | Descrição |
|---|---|
| 0.1.0 | Documento preliminar |
| 1.0.0 | Consolidação inicial das decisões aprovadas |
| 1.1.0 | Design System como requisito transversal de UX/UI |

Alterações futuras deverão seguir versionamento semântico e o processo de governança estabelecido na Constituição.

---

**Fim do Documento Mestre — Minhas Finanças v1.1.0**

