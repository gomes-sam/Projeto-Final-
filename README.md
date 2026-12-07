# HemoLife — backend Java

Backend com **Java 21**, **Spring Boot 3.5.16** e **Maven**, com domínio relacional
migrado a partir das entidades e regras informadas do sistema Flask.
Inclui Spring Web, Spring Data JPA, driver PostgreSQL, Spring Data MongoDB,
Spring Security, Validation e Lombok. Os testes usam Spring Boot Test e Spring Security Test.

## Estrutura

```text
src/main/java/com/hemolife/
├── HemoLifeApplication.java
├── adapter/      NotificadorAdapter, EmailServiceAdapter, EmailServiceLegado
├── command/      Comando, ComandoDesfazivel, InscreverComando, AgendarExameComando,
│                 CancelarInscricaoComando, CancelarExameComando, ExecutorDeComandos
├── config/       AdminInicialConfig, DatabaseConfig, DadosIniciaisConfig, PasswordConfig, SecurityConfig
├── controller/   UsuarioController, DoadorController, OngController, AdminOngController,
│   │             ApiExceptionHandler, StatusHttpNegocio, TesteController, TesteBancoController
│   └── api/      ApiAutenticacaoController, ApiUsuarioController, ApiOngController,
│                 ApiUnidadeController, ApiInscricaoController, ApiExameController, ApiErrosHandler
├── database/     DatabaseAdapter, PostgresAdapter, MongoAdapter, DatabaseManager
├── dto/          respostas sem credenciais
├── exception/    exceções de negócio
├── facade/       DoacaoFacade
├── factory/      RespostaFactory, SucessoRespostaFactory, AlertaRespostaFactory
├── iterator/     Iterador, Agregado, AgendaDeExames, IteradorDeExames
├── model/        Usuario (com Builder), Ong, Inscricao, Unidade, Exame
├── observer/     Observador, PublicadorDeEventos, AuditoriaObservador,
│                 NotificacaoEmailObservador, EventoHemolife, TipoEvento
├── repository/   repositories JPA
├── seguranca/    AutenticacaoService, SessaoAutenticada, UsuarioLogado, ContaUsuario, ContaUsuarioService
├── service/      UsuarioService, OngService, InscricaoService, UnidadeService, ExameService
├── singleton/    HemoLifeConfigCache
├── strategy/     ValidacaoDoadorStrategy, ValidadorPerfilDoadorStrategy,
│                 ValidadorTipoSanguineoStrategy
└── template/     ProcessadorRelatorioTemplate, RelatorioExamesUsuario, RelatorioOngsUsuario
```

Os testes ficam em `src/test/java/com/hemolife/`, com uma pasta por padrão e o teste
de integração `integracao/FluxoDoacaoIntegracaoTest`, que sobe a aplicação inteira.

## Bancos de dados

- **PostgreSQL:** `jdbc:postgresql://localhost:5433/hemolife`, destinado a usuários,
  ONGs, unidades, inscrições e exames, por meio das entidades e dos repositories JPA.
- **MongoDB:** `mongodb://localhost:27017/hemolife`, destinado aos arquivos binários
  (PDFs, exames anexados, imagens, documentos e comprovantes) via **GridFS**.
  O Spring Boot disponibiliza `GridFsTemplate` automaticamente. Sem um bucket explícito
  na configuração atual, usa o padrão `fs`, com as coleções `fs.files` e `fs.chunks`,
  criadas no primeiro armazenamento.
  Futuramente, serviços poderão receber `GridFsTemplate` por injeção de dependência;
  os registros relacionais poderão guardar o identificador do arquivo correspondente.

As entidades, repositories e Services estão implementados; não há controllers de negócio,
autenticação ou upload. Na configuração atual, o Hibernate usa `ddl-auto=update`,
que pode criar ou atualizar o schema das cinco entidades ao iniciar a aplicação.
O banco PostgreSQL precisa existir antes de iniciar a aplicação.

## Configuração por ambiente

| Variável | Uso | Padrão |
| --- | --- | --- |
| `POSTGRES_USER` | Usuário PostgreSQL | Obrigatória, sem valor no projeto |
| `POSTGRES_PASSWORD` | Senha PostgreSQL | Obrigatória, sem valor no projeto |
| `SPRING_DATASOURCE_URL` | Sobrescreve a URL JDBC configurada | `jdbc:postgresql://localhost:5433/hemolife` |
| `MONGODB_URI` | URI MongoDB, incluindo autenticação se necessária | `mongodb://localhost:27017/hemolife` |

Para MongoDB com autenticação, defina `MONGODB_URI` com usuário, senha e `authSource`
adequados à sua instalação. Codifique caracteres especiais das credenciais na URI.
Nenhuma credencial é incluída no código ou em arquivos de exemplo.
O Spring Boot não carrega arquivos `.env` automaticamente: configure as variáveis
no terminal ou na configuração de execução do IntelliJ.

## Executar no Windows / PowerShell

1. Instale ou selecione um **JDK 21** e configure `JAVA_HOME` para sua pasta.
   Nesta máquina há um JDK em `C:\Users\Samuel\.jdks\ms-21.0.11`:

   ```powershell
   $env:JAVA_HOME = 'C:\Users\Samuel\.jdks\ms-21.0.11'
   .\mvnw.cmd -version
   ```

2. Inicie PostgreSQL na porta **5433** e MongoDB na porta **27017**. Em uma sessão
   PostgreSQL com permissão de criação (por exemplo, pelo pgAdmin), crie o banco
   caso ainda não exista:

   ```sql
   CREATE DATABASE hemolife;
   ```

   O usuário da aplicação deve ter permissão de conexão e acesso ao schema desse banco.

3. Na raiz do projeto, forneça as credenciais sem gravá-las no código nem no histórico:

   ```powershell
   $credencial = Get-Credential -Message 'Credenciais do PostgreSQL para o HemoLife'
   $env:POSTGRES_USER = $credencial.UserName
   $env:POSTGRES_PASSWORD = $credencial.GetNetworkCredential().Password
   # Opcional: solicite a URI caso seu MongoDB tenha autenticacao ou outro endereco.
   # $env:MONGODB_URI = Read-Host 'URI completa do MongoDB'
   .\mvnw.cmd spring-boot:run
   ```

   Mantenha esse terminal aberto. Use `Ctrl+C` para parar a aplicação.
   O Maven Wrapper baixa o Maven e as dependências na primeira execução; é necessário
   acesso à internet nessa etapa. Não é preciso instalar Maven globalmente.

4. Em outro terminal, consulte:

   ```powershell
   Invoke-RestMethod -Uri 'http://localhost:5000/api/teste' | ConvertTo-Json -Compress
   ```

   Resposta HTTP **200**, com `Content-Type: application/json`:

   ```json
   {"mensagem":"Backend HemoLife Java funcionando"}
   ```

Essa rota testa a camada HTTP; ela não executa verificações de saúde dos bancos.
Na inicialização normal, o JPA precisa conectar ao PostgreSQL. O cliente MongoDB
pode iniciar mesmo com o servidor indisponível; `verificarConexao()` permite testar
a conexão explicitamente e informa a falha com `DatabaseConnectionException`.

### Testar as conexões reais pelo navegador

Com os bancos configurados e a aplicação iniciada, abra as rotas públicas temporárias:

- [http://localhost:5000/api/teste-postgres](http://localhost:5000/api/teste-postgres)
- [http://localhost:5000/api/teste-mongo](http://localhost:5000/api/teste-mongo)

O `TesteBancoController` recebe o `DatabaseManager` Singleton registrado por `DatabaseConfig`,
obtém o adapter pelo nome (`postgres` ou `mongo`) e executa `verificarConexao()` a cada
requisição. O PostgreSQL usa uma conexão JDBC real; o MongoDB recebe um comando `ping` real.

Respostas de sucesso, com HTTP **200**:

```json
{"success":true,"banco":"PostgreSQL","mensagem":"PostgreSQL conectado"}
```

```json
{"success":true,"banco":"MongoDB","mensagem":"MongoDB conectado"}
```

Se o adapter indicar falha, a rota retorna HTTP **500**, com uma mensagem simples:

```json
{"success":false,"banco":"PostgreSQL","mensagem":"Erro ao conectar ao PostgreSQL"}
```

Para MongoDB, os campos `banco` e `mensagem` usam `MongoDB`. A resposta não inclui
a exceção original, credenciais ou stack trace. No navegador, abra as ferramentas do
desenvolvedor (F12), selecione **Rede / Network** e recarregue a página para ver o status HTTP.

A aplicação precisa ter iniciado para responder às rotas. Se o PostgreSQL impedir a
inicialização do JPA, corrija a conexão antes de testar pelo navegador. Uma indisponibilidade
durante a execução será apresentada pela rota como HTTP 500, após o timeout do driver/pool.
Essas rotas são temporárias; sua remoção posterior deve incluir os caminhos públicos
adicionados em `SecurityConfig`. A rota `/api/teste` mantém a resposta original.

### Pelo IntelliJ IDEA

Abra o `pom.xml` como projeto ou use **Add as Maven Project** e recarregue o Maven.
Selecione **JDK 21** no Project SDK e no Maven Runner; a configuração anterior usava Java 23.
Configure as variáveis de ambiente na execução de `HemoLifeApplication` e execute seu `main`.
O Maven define `src/main/java`, `src/main/resources` e `src/test/java` como raízes apropriadas.

### Testes e JAR executável

```powershell
.\mvnw.cmd clean verify
# Para executar o JAR, mantenha as variaveis de ambiente e os bancos configurados:
& "$env:JAVA_HOME\bin\java.exe" -jar target\hemolife-0.0.1-SNAPSHOT.jar
```

Os testes automatizados não exigem bancos externos nem credenciais reais. São 224 testes. Os testes
de persistência iniciam um PostgreSQL real temporário, isolado da configuração da aplicação,
para verificar entidades, repositories, Services, relacionamentos e constraints.
Os demais testes validam regras dos Services, domínio, JSON e acesso HTTP, Singleton,
o registro dos adapters e o tratamento de falhas de conexão.
Os testes das duas rotas de banco exercitam os adapters reais registrados no Singleton,
simulando somente o `DataSource`/`Connection` e o `MongoTemplate`. Cobrem sucesso, HTTP 500
sem detalhes internos e bloqueio de POST mesmo com usuário e token CSRF válidos.
As rotas de diagnóstico continuam testadas com clientes simulados; os testes de
persistência não validam a configuração de conexão dos seus bancos locais ou o MongoDB.
Em Linux/macOS, use `sh mvnw` no lugar de `.\mvnw.cmd` e exporte as mesmas variáveis.

## Padrões de projeto

| Padrão | Onde está | Como é usado |
| --- | --- | --- |
| Facade | `facade/DoacaoFacade` | Ponto de entrada único: inscrever, cancelar inscrição, agendar e cancelar exame, desfazer, próximo exame e relatórios |
| Strategy | `strategy/` | A Facade executa todas as regras de validação do doador antes de inscrever ou agendar |
| Command | `command/` | Cada operação vira um comando executado pelo `ExecutorDeComandos`; inscrição e agendamento podem ser desfeitos |
| Observer | `observer/` | Cada comando publica um evento; `AuditoriaObservador` registra e `NotificacaoEmailObservador` avisa o doador |
| Adapter | `adapter/` e `database/` | `EmailServiceAdapter` adapta o `EmailServiceLegado`; `PostgresAdapter` e `MongoAdapter` adaptam os bancos |
| Singleton | `singleton/HemoLifeConfigCache` e `database/DatabaseManager` | Configuração única (remetente do e-mail) e registro único dos adapters de banco |
| Factory Method | `factory/` | `RespostaFactory.responder()` usa o método fábrica `criarMensagem()`, definido por cada subclasse |
| Template Method | `template/` | `gerarRelatorio()` é `final` e fixa os passos; as subclasses definem cabeçalho e dados |
| Iterator | `iterator/` | `AgendaDeExames` cria iteradores que percorrem todos os exames ou só os agendados |
| Builder | `model/Usuario` | `UsuarioService.criar()` monta o usuário com `Usuario.builder()` |

As rotas do doador (`DoadorController`) chamam a `DoacaoFacade`, então inscrever,
cancelar inscrição, agendar e cancelar exame pelo site passam por todos esses padrões.

### Fluxo

```text
DoacaoFacade
 ├─ Strategy: valida o doador
 ├─ Command: ExecutorDeComandos executa o comando e guarda o histórico para desfazer
 │    └─ Observer: PublicadorDeEventos avisa os observadores
 │         ├─ AuditoriaObservador
 │         └─ NotificacaoEmailObservador → Adapter → Singleton (remetente)
 ├─ Iterator: AgendaDeExames encontra o próximo exame agendado
 ├─ Template Method: relatórios de exames e ONGs
 └─ Factory Method: monta a resposta de sucesso ou alerta
```

`DatabaseConfig` registra os adapters de banco no `DatabaseManager`, e o
`TesteBancoController` usa esse registro nas rotas `/api/teste-postgres` e `/api/teste-mongo`.

## API da plataforma

As rotas seguem o que o `HemoLife-Frontend` já chama. O login cria uma sessão
(cookie `JSESSIONID`), e o frontend precisa enviar `credentials: 'include'`, como já faz.

| Método e rota | Quem pode | O que faz |
| --- | --- | --- |
| `POST /usuarios/cadastrar` | público | Cadastra doador ou admin (`nome`, `email`, `senha`, `perfil`, `tipo_sanguineo`, `codigo_admin`) |
| `POST /usuarios/login` | público | Login de doador ou admin (`email`, `senha`, `perfil`) |
| `GET /usuarios/session` | público | Diz se há sessão e qual usuário está logado |
| `POST /usuarios/logout` | logado | Encerra a sessão |
| `POST /ong/cadastrar` | público | Cadastra ONG (`nome`, `email`, `senha`, `cnpj`) |
| `POST /ong/login` | público | Login de ONG |
| `GET /ong/membros` | ONG | Doadores inscritos na ONG |
| `GET /usuarios/ongs` | doador | ONGs e ids das ONGs em que o doador está inscrito |
| `POST /usuarios/ongs/inscrever/{id}` | doador | Inscrição pela `DoacaoFacade` |
| `POST /usuarios/ongs/cancelar/{id}` | doador | Cancela inscrição pela `DoacaoFacade` |
| `GET /usuarios/minhas-ongs` | doador | ONGs do doador |
| `GET /usuarios/exames` | doador | Exames, ONGs inscritas e unidades |
| `POST /usuarios/exames` | doador | Agenda exame pela `DoacaoFacade` (`ong_id`, `unidade_id`, `data_exame`, `horario`) |
| `POST /usuarios/exames/{id}/cancelar` | doador | Cancela exame pela `DoacaoFacade` |
| `GET /usuarios/admin/ongs` | admin | Lista ONGs |
| `POST /usuarios/admin/ongs/cadastrar` | admin | Cadastra ONG |
| `GET`, `PUT`, `DELETE /usuarios/admin/ongs/{id}` | admin | Consulta, edita e remove ONG |

As respostas de erro seguem o formato `{"success": false, "message": "..."}`, com
401 para quem não está logado, 403 para perfil sem permissão, 404 para registro
inexistente e 409 para dados duplicados ou em uso.

## API do painel administrativo (Front-hemolife)

O painel em React/TypeScript (`Front-hemolife`) usa as rotas `/api`, com login HTTP Basic
de uma conta ADMIN em cada requisição e sem sessão.

| Método e rota | Quem pode | O que faz |
| --- | --- | --- |
| `GET /api/auth/me` | logado | Dados da conta que fez login |
| `GET /api/ongs`, `GET /api/unidades` | público | Listas de ONGs e unidades |
| `GET /api/usuarios` | admin | Todos os usuários, com telefone e cidade |
| `POST /api/usuarios` | admin | Cadastra doador (`nome`, `email`, `senha`, `tipoSanguineo`, `telefone`, `cidade`) |
| `POST /api/ongs`, `POST /api/unidades` | admin | Cadastra ONG e unidade |
| `GET /api/inscricoes`, `GET /api/exames` | admin | Todas as inscrições e exames |
| `POST /api/inscricoes` | admin | Inscreve doador pela `DoacaoFacade` (`usuarioId`, `ongId`) |
| `POST /api/exames` | admin | Agenda exame pela `DoacaoFacade` (`usuarioId`, `ongId`, `unidadeId`, `dataExame`, `horario`) |
| `DELETE /api/exames/{id}` | admin | Cancela exame pela `DoacaoFacade` |

Erros voltam como `{"mensagem": "..."}`. O primeiro administrador é criado na
inicialização a partir de `HEMOLIFE_ADMIN_EMAIL` e `HEMOLIFE_ADMIN_SENHA`.

## Segurança

- Senhas são gravadas com BCrypt (custo 12). O login compara o hash e usa o mesmo
  tempo de resposta para email inexistente e senha errada.
- O login troca o id da sessão, e o cookie de sessão é `HttpOnly` e `SameSite=Lax`.
- Cada perfil só acessa as próprias rotas, e cada doador só vê e altera os próprios
  exames e inscrições, porque o id vem da sessão, nunca da requisição.
- CSRF: requisições `application/json` são aceitas sem token, porque o navegador só
  envia esse tipo para outro site depois de uma checagem CORS, e o CORS só libera as
  origens de `hemolife.cors.origens`. Formulários e outros tipos continuam exigindo token.
- A API `/api` não usa cookie nem sessão: cada requisição leva o login HTTP Basic, então
  não há CSRF nessa parte. A resposta 401 não manda `WWW-Authenticate`, para o navegador
  não abrir a janela de login dele.
- O cadastro de admin exige o código definido na variável `HEMOLIFE_CODIGO_ADMIN`.
  Sem essa variável, o cadastro de admin fica desativado.
- Contas antigas do sistema Flask não têm hash BCrypt e precisam ser cadastradas de novo.

## Configurações extras

| Variável | Para que serve | Padrão |
| --- | --- | --- |
| `HEMOLIFE_ADMIN_EMAIL` e `HEMOLIFE_ADMIN_SENHA` | Criam o primeiro administrador, se ainda não existir | vazio (não cria) |
| `HEMOLIFE_ADMIN_NOME` | Nome desse administrador | `Administrador` |
| `HEMOLIFE_CODIGO_ADMIN` | Código pedido no cadastro de admin | vazio (cadastro de admin desligado) |
| `HEMOLIFE_CORS_ORIGENS` | Origens do frontend liberadas no CORS | `http://localhost:5173,http://127.0.0.1:5173` |

Se a tabela `unidades` estiver vazia ao iniciar, a aplicação cria três unidades
iniciais para a tela de exames funcionar. Para desligar, use
`hemolife.dados-iniciais.unidades=false`.

## Referências

- [Requisitos do Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/system-requirements.html)
- [GridFS no Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/mongodb/template-gridfs.html)
- [Maven Wrapper](https://maven.apache.org/tools/wrapper/)
