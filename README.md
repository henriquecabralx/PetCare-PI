# PetCare – Sistema de Gestão para Pet Shop

[Agenda do dia](docs/ux/02_prototipos_visuais/01_agenda.png)

## Status do projeto

**Em desenvolvimento.** As funcionalidades principais (cadastros, agenda e relatório) estão prontas e gravam os dados no MySQL. As próximas evoluções estão em [Próximos passos](#próximos-passos).

## Objetivo do software

O PetCare serve para organizar o dia a dia de pet shops de pequeno e médio porte. Ele substitui cadernos, planilhas e mensagens de WhatsApp por um único sistema desktop, no qual a recepção cadastra clientes e seus pets, mantém o catálogo de serviços, marca banhos e tosas sem conflito de horário e acompanha o faturamento.

**Quem usa:** atendente (cadastros e agenda), banhista/tosador (conclui os atendimentos) e proprietário (preços e relatório de faturamento).

## Funcionalidades do sistema (requisitos)

### Requisitos funcionais

| Código | Funcionalidade |
|---|---|
| RF01 | Cadastrar, consultar, alterar e excluir clientes (nome, CPF, telefone, e-mail), com busca por nome ou CPF |
| RF02 | Cadastrar, alterar e remover os pets de cada cliente (nome, espécie, raça, nascimento) |
| RF03 | Manter o catálogo de serviços (nome, descrição, preço e duração) |
| RF04 | Criar agendamentos, escolhendo cliente, pet, serviço, data e hora |
| RF05 | Consultar a agenda por dia, com resumo de agendados, concluídos, cancelados e faturamento |
| RF06 | Concluir ou cancelar um atendimento agendado |
| RF07 | Consultar o histórico de atendimentos |
| RF08 | Gerar o relatório de faturamento por período e exportá-lo em CSV |

### Regras de negócio

- **RN01** – Todo pet pertence a um cliente; um cliente pode ter vários pets.
- **RN02** – O CPF é obrigatório, deve ser válido e não pode se repetir.
- **RN03** – Não pode haver dois atendimentos agendados no mesmo horário (garantido também pelo banco de dados).
- **RN04** – Só é possível concluir ou cancelar atendimentos com situação "Agendado".
- **RN05** – O preço do serviço fica registrado no agendamento; mudar o preço depois não altera o histórico.
- **RN06** – Não é permitido agendar em data ou hora que já passaram.
- **RN07** – Cliente, pet ou serviço que já tenha atendimentos não pode ser excluído.

### Requisitos não funcionais

- Aplicação desktop em Java, com banco de dados MySQL acessado via JDBC.
- Interface pensada para uso rápido na recepção, com uso completo pelo teclado, contraste de cores no nível WCAG AA e mensagens de erro em português.
- Código organizado em camadas (telas, regras de negócio, acesso a dados e modelo).

## Tecnologias

- **Java 17**
- **Java Swing** (interface gráfica desktop)
- **NetBeans** (ambiente de desenvolvimento)
- **MySQL 8** e **MySQL Workbench** (banco de dados)
- **JDBC** com MySQL Connector/J (acesso ao banco)
- **UML** (diagrama de classes)
- **Git e GitHub** (versionamento)

## Time de desenvolvedores

| Nome | Função | GitHub |
|---|---|---|
| henriquecabralx | Desenvolvimento do projeto | [@henriquecabralx](https://github.com/henriquecabralx) |

## Como executar

1. **Banco de dados:** no MySQL Workbench, execute `sql/01_estrutura.sql` e depois `sql/02_dados_iniciais.sql`.
2. **Configuração:** copie `petcare.properties.exemplo` para `petcare.properties` e coloque o usuário e a senha do seu MySQL.
3. **NetBeans:** abra a pasta do projeto, adicione a biblioteca **MySQL JDBC Driver** (botão direito em *Bibliotecas* > *Adicionar biblioteca*) e execute com **F6**. A classe principal é `petcare.Main`.

Sem o NetBeans, coloque o `mysql-connector-j-*.jar` na pasta `lib/` e execute `compilar_e_executar.sh` (Linux/Mac) ou `compilar_e_executar.bat` (Windows). Mais detalhes estão no arquivo `LEIAME.txt`.

## Estrutura do repositório

```
src/petcare/
 ├─ ui/        telas, diálogos e componentes visuais (Swing)
 ├─ service/   regras de negócio (Sistema, Agenda, Validacao)
 ├─ dao/       acesso ao MySQL com JDBC
 ├─ model/     classes do domínio (Cliente, Pet, Servico, Agendamento)
 └─ Main.java  ponto de entrada
sql/           scripts do banco de dados (estrutura e dados de teste)
docs/          modelo do banco, diagrama de classes e projeto de interfaces (wireframes, protótipos e guia de estilo)
```

## Repositório e versionamento

Repositório: [PetCare-PI](https://github.com/henriquecabralx/PetCare-PI).

As etapas são organizadas em branches próprias, com commits descritivos e integração à `main` por Pull Requests. Após cada merge, a cópia local deve ser atualizada com `git pull --ff-only`.

| Etapa | Branch | Conteúdo |
|---|---|---|
| 1 | `etapa-1-modelo-de-classes` | Classes do modelo, UML e protótipo no console |
| 2 | `etapa-2-usabilidade-ux-ui` | Wireframes, protótipos, guia de estilo e acessibilidade |
| 3 | `etapa-3-interface-swing` | Interfaces e interações em Java Swing |
| 4 | `etapa-4-banco-mysql-jdbc` | Persistência MySQL e classes DAO |
| 5 | `etapa-5-versionamento-readme` | Identificação do desenvolvedor e documentação do versionamento |

As evidências da Etapa 5 são entregues em documento PDF, DOC ou DOCX, acompanhado de uma cópia deste README, conforme o enunciado.

## Documentação

- Modelo entidade-relacionamento: [`docs/diagrama_er.png`](docs/diagrama_er.png)
- Diagrama de classes (versão inicial): [`docs/diagrama_classes_petcare.png`](docs/diagrama_classes_petcare.png)
- Projeto de interfaces: [`docs/ux`](docs/ux) (wireframes, protótipos visuais, guia de estilo e mapa de navegação)

## Próximos passos

- Login com perfis de usuário (atendente e proprietário).
- Conflito de horário considerando a duração dos serviços.
- Relatórios adicionais (serviços mais vendidos e clientes frequentes).
- Backup automático do banco de dados.

---

Projeto Integrador desenvolvido no curso do Senac.
