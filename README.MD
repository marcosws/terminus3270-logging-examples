# terminus3270-logging-examples

> **Idiomas:** **Português** | [English](README.en.MD)

Projeto de exemplo em Java demonstrando como implementar e configurar diferentes estratégias de **logging** com a biblioteca [`terminus3270`](https://mvnrepository.com/artifact/io.github.marcosws/terminus3270) (`1.1.0`), implementando a interface `TerminusLogger`.

Os exemplos utilizam o simulador embutido **`fakes3270`** para executar um fluxo completo de consulta de saldo em uma tela 3270 (login, navegação de menu, leitura de campos e encerramento de sessão), sem necessidade de um mainframe real.

---

## Sumário

- [Tecnologias e Dependências](#tecnologias-e-dependências)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Cenários Demonstrados](#cenários-demonstrados)
- [Como Implementar um Logger Customizado](#como-implementar-um-logger-customizado)
- [Configuração dos Frameworks de Log](#configuração-dos-frameworks-de-log)
- [Como Executar](#como-executar)
- [Exemplo de Saída de Log](#exemplo-de-saída-de-log)
- [Observações](#observações)

---

## Tecnologias e Dependências

Conforme definido em [`pom.xml`](pom.xml):

| Dependência | GroupId | ArtifactId | Versão | Uso |
| --- | --- | --- | --- | --- |
| **Terminus 3270** | `io.github.marcosws` | `terminus3270` | `1.1.0` | Automação/emulação de terminal 3270 e interface `TerminusLogger` |
| **SLF4J API** | `org.slf4j` | `slf4j-api` | `2.0.20` | Fachada de logging |
| **Logback Classic** | `ch.qos.logback` | `logback-classic` | `1.5.38` | Implementação do SLF4J |
| **Log4j 2 Core** | `org.apache.logging.log4j` | `log4j-core` | `2.26.1` | Implementação do Apache Log4j 2 |
| **JUnit** *(test)* | `junit` | `junit` | `3.8.1` | Testes unitários gerados pelo arquétipo Maven |

**Pré-requisitos:**
- **Java 9+** (o código utiliza `List.of(...)` e `Map.of(...)` em `CheckBalance.java`)
- **Apache Maven** (ou IDE com suporte a Maven, como Eclipse / IntelliJ)
- Sistema operacional **Linux**, **macOS** ou **Windows** (o projeto inclui os binários do `fakes3270` para `linux-x64` e `windows-x64`)

---

## Estrutura do Projeto

```text
terminus3270-logging-implements-examples/
├── pom.xml
├── logs/
│   ├── application-log4j2.log          # Arquivo gerado pelo cenário Log4j2
│   └── application-slf4j.log           # Arquivo gerado pelo cenário SLF4J/Logback
└── src/
    ├── main/
    │   ├── java/com/github/marcosws/terminus3270logexamples/
    │   │   ├── ExecuteCheckBalance.java          # Classe principal (executa os 3 cenários)
    │   │   ├── loggerimpl/
    │   │   │   ├── Log4j2TerminusLogger.java     # Implementação de TerminusLogger com Log4j2
    │   │   │   └── Slf4jTerminusLogger.java      # Implementação de TerminusLogger com SLF4J
    │   │   ├── scenarios/
    │   │   │   ├── ChechBalanceWithSlf4j.java    # Cenário usando SLF4J + Logback
    │   │   │   ├── CheckBalanceWithLog4j2.java   # Cenário usando Log4j2
    │   │   │   ├── CheckBalanceLoggerNoOp.java   # Cenário usando NoOpTerminusLogger
    │   │   │   └── script/
    │   │   │       └── CheckBalance.java         # Script 3270 compartilhado pelos cenários
    │   │   └── utils/
    │   │       └── ConfigFakeS3270.java          # Extrai o binário fakes3270 e define s3270.path
    │   └── resources/
    │       ├── log4j2.xml                        # Configuração do Log4j2
    │       ├── logback.xml                       # Configuração do Logback (SLF4J)
    │       └── fakes3270/bin/
    │           ├── linux-x64/fakes3270
    │           └── windows-x64/fakes3270.exe
    └── test/java/com/github/marcosws/terminus3270logexamples/
        └── AppTest.java
```

---

## Cenários Demonstrados

A classe [`ExecuteCheckBalance`](src/main/java/com/github/marcosws/terminus3270logexamples/ExecuteCheckBalance.java) executa sequencialmente três cenários que rodam o mesmo roteiro (`CheckBalance.checkBalanceExecution`), variando apenas a instância de `TerminusLogger` injetada na sessão `S3270Session`:

1. **`ChechBalanceWithSlf4j`** — utiliza `Slf4jTerminusLogger` (SLF4J + Logback), enviando logs para o console e para `logs/application-slf4j.log`.
2. **`CheckBalanceWithLog4j2`** — utiliza `Log4j2TerminusLogger` (Apache Log4j 2), enviando logs para o console e para `logs/application-log4j2.log`.
3. **`CheckBalanceLoggerNoOp`** — utiliza `NoOpTerminusLogger.INSTANCE` (fornecido pela própria biblioteca `terminus3270`), suprimindo toda a saída de log.

### Roteiro executado (`CheckBalance`)

1. Configura o binário temporário do `fakes3270` através de `ConfigFakeS3270.configSetup(CheckBalance.class)` e lê a propriedade de sistema `s3270.path`.
2. Cria a sessão `S3270Session` com o logger informado e o emulador em modo `EmulatorMode.HEADLESS_MODE`.
3. Conecta em `fake:23`.
4. Realiza login com `TESTE` / `1234`.
5. Localiza dinamicamente a opção `- SALDO` na tela e acessa a consulta.
6. Lê dados da tela por posição (`CursorPosition`) e por rótulo (`Conta:`, `Titular:`, `Saldo atual:`, `Limite:`, `Status:`).
7. Retorna com `PF3` duas vezes, desconecta (`disconnect()`) e encerra a sessão (`quit()`).

---

## Como Implementar um Logger Customizado

Para integrar a biblioteca `terminus3270` ao framework de log de sua preferência, basta implementar a interface `io.github.marcosws.terminus3270.logger.TerminusLogger`, que expõe os métodos:

- `isDebugEnabled()`
- `trace(String message, Object... args)`
- `debug(String message, Object... args)`
- `info(String message, Object... args)`
- `warn(String message, Object... args)`
- `error(String message, Object... args)`
- `error(String message, Throwable throwable, Object... args)`

Depois, passe a instância para um dos construtores de `S3270Session` (conforme exemplificado em `CheckBalance.java`):

```java
// Usa o s3270 padrão e NoOp Logger
S3270Session session = new S3270Session();

// Usa o s3270 padrão e um logger customizado
S3270Session session = new S3270Session(logger);

// Usa binário customizado (s3270, ws3270, etc.) e NoOp Logger
S3270Session session = new S3270Session(List.of(path), Map.of());

// Usa binário customizado e um logger customizado
S3270Session session = new S3270Session(List.of(path), Map.of(), logger);
```

### Exemplo com SLF4J (`Slf4jTerminusLogger`)

```java
TerminusLogger logger = new Slf4jTerminusLogger(ChechBalanceWithSlf4j.class);
S3270Session session = new S3270Session(List.of(path), Map.of(), logger);
```

### Exemplo com Log4j2 (`Log4j2TerminusLogger`)

```java
TerminusLogger logger = new Log4j2TerminusLogger(CheckBalanceWithLog4j2.class);
S3270Session session = new S3270Session(List.of(path), Map.of(), logger);
```

### Desabilitando logs (`NoOpTerminusLogger`)

```java
TerminusLogger logger = NoOpTerminusLogger.INSTANCE;
S3270Session session = new S3270Session(List.of(path), Map.of(), logger);
```

---

## Configuração dos Frameworks de Log

Ambos os arquivos de configuração definem saída simultânea para **Console** e **Arquivo rotativo** (limite de `10MB`, retenção de até `5` arquivos compactados em `.gz`), com nível **`DEBUG`** para o pacote `com.github.marcosws.terminus3270logexamples` (`additivity="false"`) e nível **`INFO`** para o logger raiz (`root`):

- **SLF4J / Logback** — [`src/main/resources/logback.xml`](src/main/resources/logback.xml)
  - Arquivo de saída: `logs/application-slf4j.log`
  - Padrão de rotação: `logs/application-slf4j-%d{yyyy-MM-dd}.%i.log.gz`
  - Formato: `%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n`

- **Log4j 2** — [`src/main/resources/log4j2.xml`](src/main/resources/log4j2.xml)
  - Arquivo de saída: `logs/application-log4j2.log`
  - Padrão de rotação: `logs/application-log4j2-%d{yyyy-MM-dd}-%i.log.gz`
  - Formato: `%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n`
  - `monitorInterval="30"` para recarregamento automático de alterações na configuração.

---

## Como Executar

### Pela IDE (Eclipse / IntelliJ)

Importe o projeto como um projeto Maven e execute a classe:

```text
com.github.marcosws.terminus3270logexamples.ExecuteCheckBalance
```

### Pelo terminal com Maven

Compile o projeto:

```bash
mvn compile
```

Para executar a classe principal via Maven (sem alterar o `pom.xml`):

```bash
mvn exec:java -Dexec.mainClass="com.github.marcosws.terminus3270logexamples.ExecuteCheckBalance"
```

Após a execução, os logs gerados estarão disponíveis no console e nos arquivos:
- `logs/application-slf4j.log`
- `logs/application-log4j2.log`

---

## Exemplo de Saída de Log

Trecho obtido em `logs/application-slf4j.log`:

```text
2026-12-20 14:23:22.746 [main] INFO  c.g.m.t.s.ChechBalanceWithSlf4j - Initializing s3270 session
2026-12-20 14:23:22.754 [main] INFO  c.g.m.t.s.ChechBalanceWithSlf4j - Initializing S3270Emulator with provided session, Emulator Mode: HEADLESS_MODE
2026-12-20 14:23:22.754 [main] INFO  c.g.m.t.s.ChechBalanceWithSlf4j - Retrieving the current S3270Session
2026-12-20 14:23:22.754 [main] INFO  c.g.m.t.s.ChechBalanceWithSlf4j - Connecting to s3270 session at fake:23
2026-12-20 14:23:22.759 [main] INFO  c.g.m.t.s.ChechBalanceWithSlf4j - Sending command to s3270 session: connect(fake:23)
2026-12-20 14:23:22.759 [main] INFO  c.g.m.t.s.ChechBalanceWithSlf4j - Checking s3270 session state
2026-12-20 14:23:22.759 [main] INFO  c.g.m.t.s.ChechBalanceWithSlf4j - Getting ASCII screen from the host with retry mechanism
2026-12-20 14:23:22.759 [main] INFO  c.g.m.t.s.ChechBalanceWithSlf4j - Sending command to s3270 session: Ascii()
2026-12-20 14:23:22.760 [main] DEBUG c.g.m.t.s.ChechBalanceWithSlf4j - Current screen:
 FAKE3270 v2.1 - SIMULADOR MAINFRAME
                         *** BANCO FAKE - MAINFRAME ***
                    Ambiente de Testes Integracao

          Userid:
          Password:

          Dica: TESTE/1234  BLOQUEADO/1234  INATIVO/1234
```

Como o nível configurado para o pacote do projeto é `DEBUG`, o conteúdo completo da tela (`Current screen:`) também é registrado nos logs. Alterando o nível para `INFO`, apenas as operações de alto nível e comandos enviados são registrados.

---

## Observações

- **`ConfigFakeS3270`**: tenta carregar o binário do `fakes3270` pelo classpath e, caso não encontre, faz fallback para `src/main/resources/fakes3270/bin/...`. Em sistemas Unix (Linux/macOS), concede permissão de execução ao arquivo copiado para o diretório temporário.
- **Uso em macOS**: em `ConfigFakeS3270.java`, sistemas `mac` atualmente apontam para o binário `linux-x64/fakes3270`.
- **Nível de linguagem**: o arquivo `.settings/org.eclipse.jdt.core.prefs` do Eclipse está configurado para Java `1.8`, mas `CheckBalance.java` utiliza `List.of(...)` e `Map.of(...)` (introduzidos no Java 9). Utilize um JDK 9 ou superior ao compilar/executar.
- **Método `error(message, throwable, args)`**: em `Slf4jTerminusLogger` e `Log4j2TerminusLogger`, quando `throwable` não é nulo, a chamada atual repassa apenas `message` e `throwable` ao logger subjacente, sem interpolar `args`.
- **Nome da classe SLF4J**: a classe do cenário está nomeada como `ChechBalanceWithSlf4j` (mantida conforme o código-fonte).
