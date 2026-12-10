# Agenda de Contatos

Agenda de contatos em Java (console) com PostgreSQL. Permite cadastrar, consultar,
listar, editar e apagar contatos e gerar um relatório em PDF.

## Requisitos
- JDK 17 ou superior
- PostgreSQL
- Eclipse (ou outra IDE)

## 1. Banco de dados
1. Crie o banco: `CREATE DATABASE agenda;`
2. Conectado a ele, execute `database/schema.sql` (cria a tabela `contato`).

## 2. Configuração
Edite `config.properties` na raiz do projeto com a URL, o usuário e a senha do seu
PostgreSQL. Esse arquivo não vai para o Git. Use `config.example.properties` como modelo.
Alternativa: variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`.

## 3. Rodar no Eclipse
1. File > Import > General > Existing Projects into Workspace > escolha a pasta do projeto.
2. Execute `src/br/com/agenda/app/Agenda.java` (Run As > Java Application).

## Estrutura
| Pacote | Função |
|---|---|
| `br.com.agenda.model` | `Contato` (dados do contato, com id) |
| `br.com.agenda.config` | `Conexao` (lê o config.properties e abre a conexão) |
| `br.com.agenda.dao` | `ContatoDAO` (todo o SQL) |
| `br.com.agenda.relatorio` | `RelatorioPdf` (gera o PDF com iText) |
| `br.com.agenda.util` | `Console` (leitura do teclado) e `Validador` |
| `br.com.agenda.app` | `Agenda` (menu e `main`) |

Os PDFs são gravados na pasta `relatorios/`.
