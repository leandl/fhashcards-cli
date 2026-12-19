# Flashcards CLI

Aplicação de linha de comando em Java, inspirada no Anki, para gerenciar flashcards e estudar com repetição espaçada (algoritmo SM-2).

## Tecnologias

- Java 17
- Apache Maven
- SQLite via JDBC
- JUnit 5

## Requisitos

- Java 17+
- Maven 3.6.3+

## Configuração

Copie o arquivo de exemplo e ajuste se quiser:

```bash
cp .env.example .env
```

| Variável                  | Descrição                | Padrão                      |
| ------------------------- | ------------------------ | --------------------------- |
| `FLASHCARDS_DATABASE_URI` | URL JDBC do banco SQLite | `jdbc:sqlite:flashcards.db` |

O schema (`src/main/resources/database/schema.sql`) é aplicado automaticamente na primeira execução.

## Executando

Em desenvolvimento (sem gerar o jar):

```bash
./flash.sh deck list
```

Gerando o jar:

```bash
mvn clean package
java -jar target/flash.jar deck list
```

## Comandos

| Comando                                            | Descrição                   | Status |
| -------------------------------------------------- | --------------------------- | ------ |
| `flash deck create "Nome" [--description "Texto"]` | Cria um baralho             | ✅     |
| `flash deck list`                                  | Lista os baralhos           | ✅     |
| `flash deck delete <id>`                           | Exclui um baralho           | ✅     |
| `flash card create --deck <id>`                    | Cria um cartão              | ⏳     |
| `flash card list --deck <id>`                      | Lista cartões               | ⏳     |
| `flash card delete <id>`                           | Exclui um cartão            | ⏳     |
| `flash study [--deck <id>]`                        | Inicia uma sessão de estudo | ⏳     |
| `flash stats`                                      | Mostra estatísticas         | ⏳     |

Exemplo:

```
$ flash deck create "Java" --description "Fundamentos"
Baralho criado: [1] Java

$ flash deck list
Baralhos:
[1] Inglês
[2] Java - Fundamentos
1 baralho
```

## Testes

```bash
mvn test
mvn test -Dtest=DeckTest
```

## Arquitetura

Camadas, com as dependências apontando para dentro:

```
presentation -> application -> domain
infrastructure --------------> domain
```

| Camada           | Responsabilidade                                                    |
| ---------------- | ------------------------------------------------------------------- |
| `domain`         | Entidades e regras de negócio (`Deck`, `Flashcard`, `Review`, SM-2) |
| `application`    | Casos de uso (criar, listar, excluir, estudar...)                   |
| `infrastructure` | SQLite/JDBC, repositórios, inicialização do banco                   |
| `presentation`   | CLI: roteamento de comandos, handlers e saída no terminal           |

Os comandos usam o padrão Strategy: cada comando tem um `CommandHandler`, e o `CommandRouter` escolhe qual executar.

## Códigos de saída

| Código | Significado                                        |
| ------ | -------------------------------------------------- |
| `0`    | Sucesso                                            |
| `1`    | Erro de uso ou regra de negócio (mensagem simples) |
| `2`    | Erro inesperado (mensagem e stack trace)           |

## Estrutura

```
flashcards-cli/
├── pom.xml
├── flash.sh
└── src/
    ├── main/
    │   ├── java/dev/flashcards/
    │   └── resources/database/schema.sql
    └── test/java/dev/flashcards/
```
