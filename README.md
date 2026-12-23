# 📂 Santander Dev Week 2023

## 📃 Java RESTful API criada para a Santander Dev Week.

## 🚀 Principais Tecnologias
 - **Java 17**: Utilizaremos a versão LTS mais recente do Java para tirar vantagem das últimas inovações que essa linguagem robusta e amplamente utilizada oferece;
 - **Spring Boot 4**: Trabalharemos com a mais nova versão do Spring Boot, que maximiza a produtividade do desenvolvedor por meio de sua poderosa premissa de autoconfiguração;
 - **Spring Data JPA**: Exploraremos como essa ferramenta pode simplificar nossa camada de acesso aos dados, facilitando a integração com bancos de dados SQL;
 - **OpenAPI (Swagger)**: Vamos criar uma documentação de API eficaz e fácil de entender usando a OpenAPI (Swagger), perfeitamente alinhada com a alta produtividade que o Spring Boot oferece;
 - **React + Vite + TypeScript**: telas que consomem a API, na pasta `frontend`;
 - **Railway**: facilita o deploy e monitoramento de nossas soluções na nuvem, além de oferecer diversos bancos de dados como serviço e pipelines de CI/CD.

## 🧭 Comece por aqui

Existem três formas de usar esta API. Na dúvida, siga esta ordem:

| Quero... | Onde a API roda | Banco de dados | O que fazer |
|---|---|---|---|
| **Só experimentar** | Na internet (Railway) | PostgreSQL da Railway | Nada a instalar, mas exige [login](#-login-da-api-online): abra o [Swagger online](https://sdw2023-api-prd.up.railway.app/swagger-ui.html) |
| **Desenvolver e testar à vontade** | No meu computador, perfil `dev` | H2, em memória (os dados somem ao encerrar) | [Rodar no computador](#-rodar-no-computador-perfil-dev) |
| **Usar o banco da Railway no meu computador** | No meu computador, perfil `prd` | PostgreSQL da Railway | [Usar o banco da Railway](#-usar-o-banco-da-railway-perfil-prd) |

> **Atenção:** a API online exige usuário e senha. O perfil `prd` pode usar o **mesmo banco** da API online: nesse caso, o que for cadastrado em um aparece no outro.

## 🌐 Endereços (URLs)

| | Local (aplicação rodando no computador) | Online (Railway) |
|---|---|---|
| **Endereço base** | `http://localhost:8080` | `https://sdw2023-api-prd.up.railway.app` |
| **Swagger** (página de testes) | http://localhost:8080/swagger-ui.html | https://sdw2023-api-prd.up.railway.app/swagger-ui.html |
| **Cadastrar usuário** (`POST`) | `http://localhost:8080/users` | `https://sdw2023-api-prd.up.railway.app/users` |
| **Consultar usuário** (`GET`) | http://localhost:8080/users/1 | https://sdw2023-api-prd.up.railway.app/users/1 |
| **Documentação em JSON** | http://localhost:8080/v3/api-docs | https://sdw2023-api-prd.up.railway.app/v3/api-docs |
| **Verificação de saúde** (sem login) | http://localhost:8080/actuator/health | https://sdw2023-api-prd.up.railway.app/actuator/health |
| **Frontend** (telas) | http://localhost:5173 (veja [Rodar o frontend](#-rodar-o-frontend-react)) | https://sdw2023-api-prd.up.railway.app |
| **Console do banco H2** | http://localhost:8080/h2-console (só no perfil `dev`) | Não existe |

 - Os endereços locais só abrem **enquanto a aplicação está rodando** no seu computador.
 - No `GET`, troque o `1` do final pelo `id` do usuário.
 - O `POST` não funciona digitando o endereço no navegador: use o Swagger ou o terminal.
 - No online, o endereço base abre o frontend. No computador, ele fica em outra porta, a `5173`.

Para entrar no console do H2, use a JDBC URL `jdbc:h2:mem:sdw2023`, o usuário `sdw2023` e a senha em branco.

## 🔒 Login da API online

A API online e o perfil `prd` pedem usuário e senha em todos os endereços com dados, inclusive no Swagger. O frontend online usa esse mesmo login.

No computador, o perfil `dev` pede login só em `/users` e `/me`: use o usuário `dev` e a senha `dev`, ou `visitante` e `visitante` para só consultar. Eles não funcionam na API online.

Na API online, só abrem sem login a tela de entrada do frontend e a verificação de saúde (`/actuator/health`), que informa se a aplicação está no ar (`UP`) ou com problema (`DOWN`).

 - O usuário e a senha ficam nas variáveis `API_USER` e `API_PASSWORD`: no arquivo `.env` (computador) e na aba **Variables** da aplicação (Railway).
 - A senha precisa ter pelo menos 12 caracteres. Sem essas variáveis, a aplicação não sobe.
 - No navegador, uma janela pede o login ao abrir o Swagger.
 - Para trocar a senha, mude a `API_PASSWORD` na Railway e aplique o deploy.

### Acesso de visitante (só consulta)

Para conhecer o projeto online, abra https://sdw2023-api-prd.up.railway.app e entre com:

| Usuário | Senha |
|---|---|
| `visitante` | `01234567891011` |

Esse acesso é público e só permite consultar as contas, que têm dados fictícios.

**Como configurar na Railway** (é opcional: sem isso, só existe o login principal):

 1. Na Railway, abra a aba **Variables** da **aplicação** e adicione `API_VIEWER_USER` e `API_VIEWER_PASSWORD`.
 2. Use um usuário e uma senha **diferentes** dos seus. A senha também precisa ter pelo menos 12 caracteres.
 3. Aplique o deploy.

| | Seu login | Visitante |
|---|---|---|
| Ver e escolher contas | Sim | Sim |
| Cadastrar, editar e excluir | Sim | Não (`403`) |
| Swagger | Sim | Não (`403`) |

O visitante vê os dados de **todas** as contas: cadastre só dados fictícios. Para encerrar o acesso, apague as duas variáveis e aplique o deploy.

## 🧪 Testar a API

O passo a passo é o mesmo no local e no online. Só muda o endereço.

### Pelo Swagger (mais fácil)

**Cadastre um usuário:**

 1. Abra o Swagger, [local](http://localhost:8080/swagger-ui.html) ou [online](https://sdw2023-api-prd.up.railway.app/swagger-ui.html).
 2. Clique em **`POST /users`** e depois em **Try it out**.
 3. Apague o texto que está na caixa e cole o [exemplo de cadastro](#exemplo-de-cadastro).
 4. Clique em **Execute**. Se o navegador pedir login, no local use o usuário `dev` e a senha `dev`; no online, os da [API](#-login-da-api-online).
 5. Em **Server response**, deve aparecer o código `201`. Anote o `id` do usuário, que é o primeiro da resposta.

**Consulte o usuário:**

 1. Clique em **`GET /users/{id}`** e depois em **Try it out**.
 2. Digite o `id` que você anotou e clique em **Execute**.
 3. Deve aparecer o código `200` com os dados do usuário.

**Outras operações:**

| Endereço | O que faz | Resposta |
|---|---|---|
| `GET /users` | Lista todos os usuários | `200` |
| `PUT /users/{id}` | Altera um usuário. Use o mesmo formato do [exemplo de cadastro](#exemplo-de-cadastro) | `200` |
| `DELETE /users/{id}` | Exclui o usuário, com a conta, o cartão, as features e as news dele | `204`, sem texto |

> **Atenção:** o `PUT` troca **todos** os dados. O que você não enviar fica vazio, por isso envie também o que não mudou. A exclusão não pode ser desfeita.

### Pelo terminal (PowerShell 7)

Escolha **um** dos endereços:

```powershell
# Local, perfil dev (usuário dev, senha dev)
$api = "http://localhost:8080"; $login = @{ Authentication = "Basic"; Credential = Get-Credential dev; AllowUnencryptedAuthentication = $true }

# Online (pede o usuário e a senha da API)
$api = "https://sdw2023-api-prd.up.railway.app"; $login = @{ Authentication = "Basic"; Credential = Get-Credential }
```

Cadastre um usuário e consulte o que foi criado:

```powershell
$numero = Get-Random -Minimum 10000000 -Maximum 99999999
$body = @"
{
  "name": "Teste",
  "account": { "number": "$numero-0", "agency": "0001", "balance": 100.00, "limit": 500.00 },
  "card": { "number": "xxxx xxxx $numero", "limit": 1000.00 },
  "features": [],
  "news": []
}
"@
$usuario = Invoke-RestMethod "$api/users" -Method Post -ContentType "application/json" -Body $body @login
Invoke-RestMethod "$api/users/$($usuario.id)" @login
```

Liste, altere e exclua esse mesmo usuário:

```powershell
Invoke-RestMethod "$api/users" @login

$usuario.name = "Teste alterado"
$body = $usuario | ConvertTo-Json -Depth 5
Invoke-RestMethod "$api/users/$($usuario.id)" -Method Put -ContentType "application/json; charset=utf-8" -Body $body @login

Invoke-RestMethod "$api/users/$($usuario.id)" -Method Delete @login
```

### Exemplo de cadastro

Para cadastrar mais de um usuário, troque o número da conta (`account.number`) e o do cartão (`card.number`), que não podem se repetir.

```json
{
  "name": "Wagner",
  "account": {
    "number": "00000000-0",
    "agency": "0000",
    "balance": 1327.67,
    "limit": 7000.00
  },
  "features": [
    {
      "icon": "URL",
      "description": "Descrição da Feature"
    }
  ],
  "card": {
    "number": "xxxx xxxx xxxx 0000",
    "limit": 5000.00
  },
  "news": [
    {
      "icon": "URL",
      "description": "Descrição da Novidade"
    }
  ]
}
```

### O que cada resposta significa

| Código | Significado |
|---|---|
| `200` | Deu certo: usuários listados, encontrado ou alterado |
| `201` | Usuário cadastrado |
| `204` | Usuário excluído |
| `400` | O JSON está com erro de escrita, ou o `id` não é um número |
| `401` | Faltou o login, ou o usuário ou a senha estão errados. Veja [Login da API online](#-login-da-api-online) |
| `404` com `Resource ID not found.` | Não existe usuário com esse `id`. A API está funcionando |
| `422` com `This Account number already exists.` | O número da conta já foi usado. Troque-o |
| `422` com `This Card number already exists.` | O número do cartão já foi usado. Troque-o |
| `422` com `... is required.` | Falta o nome, o número da conta ou o número do cartão |
| `422` com `Invalid or repeated data.` | Algum valor é longo demais, grande demais ou repetido |
| `500` com `Unexpected server error` | Erro inesperado na aplicação. Veja os logs |
| `502` (só no online) | A aplicação está fora do ar na Railway. Veja [Publicar na Railway](#-publicar-na-railway-deploy) |
| Página não abre (só no local) | A aplicação não está rodando no seu computador |

## 💻 Rodar no computador (perfil `dev`)

Use este modo para desenvolver. Ele não precisa de banco instalado nem do arquivo `.env`.

### 1. Instale o Java 17

No Windows, instale o [mise](https://mise.jdx.dev), que baixa a versão certa do Java:

```shell
winget install jdx.mise
```

Depois, **feche o terminal e o VS Code e abra de novo**. Isso só é necessário na primeira vez.

No Linux/macOS, instale o mise pelo site dele e rode `mise install` na raiz do projeto.

### 2. Abra um terminal na raiz do projeto

A raiz é a pasta `santander-dev-week-2023`, onde está o arquivo `rodar-api.cmd`. Não é a pasta `frontend`.

### 3. Suba a API

Windows (PowerShell ou `cmd`):

```powershell
.\rodar-api.cmd
```

Esse comando encontra o Java, escolhe o perfil `dev` e sobe a API. Também dá para abrir com dois cliques no arquivo.

Linux/macOS:

```bash
mise exec -- sh ./gradlew bootRun
```

### 4. Espere a mensagem `Started Application`

Deixe o terminal aberto enquanto usa a aplicação. É normal a barra do Gradle ficar parada em `80% EXECUTING`.

### 5. Abra no navegador

Abra o Swagger em http://localhost:8080/swagger-ui.html e siga [Testar a API](#-testar-a-api).

O perfil `dev` usa um banco H2 em memória: ele começa vazio e os dados são perdidos ao encerrar a aplicação.

### 6. Para encerrar

Use `Ctrl+C` no terminal. Se aparecer `BUILD FAILED` nesse momento, pode ignorar: é só o Gradle avisando que a aplicação foi interrompida.

### Problemas comuns

| Mensagem | O que fazer |
|---|---|
| `rodar-api.cmd` não é reconhecido | O terminal está em outra pasta, como a `frontend`. Vá para a raiz do projeto e use `.\` antes do nome |
| `A porta 8080 ja esta em uso` | A API provavelmente já está rodando em outro terminal. Abra o [Swagger](http://localhost:8080/swagger-ui.html) para conferir |
| `Nao encontrei o Java` | Siga o passo 1 e abra um terminal novo |
| A API não aceita o usuário `dev` e a senha `dev` | Ela subiu no perfil `prd`. Encerre-a com `Ctrl+C` e use `.\rodar-api.cmd` |
| `JAVA_HOME is not set` ou `java` não é reconhecido | Use `.\rodar-api.cmd`, que encontra o Java sozinho. Nos outros comandos, comece com `mise exec --`, como nos exemplos deste README |
| `mise` não é reconhecido | O terminal foi aberto antes da instalação do mise. Feche o terminal e o VS Code e abra de novo |

### Testes automatizados

Windows (PowerShell):

```powershell
mise exec -- .\gradlew.bat test
```

Linux/macOS:

```bash
mise exec -- sh ./gradlew test
```

Para testar o frontend, rode `npm test` dentro da pasta `frontend`.

Os mesmos testes rodam sozinhos no GitHub em cada pull request para a `main`. Espere o ✅ antes do merge. Se aparecer ❌, clique em **Details** para ver qual teste falhou.

## 🎨 Rodar o frontend (React)

O frontend fica na pasta `frontend`. Depois do login, ele simula a tela de uma conta bancária. O link **Administrar dados**, no canto superior direito, permite escolher qual conta aparece e também buscar, cadastrar, editar e excluir usuários. Ele precisa do [Node.js](https://nodejs.org) 22.12 ou mais novo.

 1. Em um terminal na raiz do projeto, suba a API e deixe esse terminal aberto:

    ```powershell
    .\rodar-api.cmd
    ```

    Espere a mensagem `Started Application`. No Linux/macOS, ou se der erro, veja [Rodar no computador](#-rodar-no-computador-perfil-dev).
 2. Abra **outro** terminal na raiz do projeto e rode:

    ```shell
    cd frontend
    npm install
    npm run dev
    ```

 3. Abra http://localhost:5173 no navegador.
 4. Entre com o usuário `dev` e a senha `dev`.
 5. Clique em **Administrar dados** e depois em **Cadastrar usuário**. A lista começa vazia, porque o banco do perfil `dev` fica na memória e se perde ao encerrar a API.

Em **Administrar dados**, use **Ver conta** para trocar a conta da tela inicial, ou **Editar** e **Excluir**. Ao salvar, a tela abre a conta salva. O login fica só na memória da página: ao recarregar, é preciso entrar de novo.

O deploy publica as telas junto com a API, em https://sdw2023-api-prd.up.railway.app. Online, entre com o [login da API](#-login-da-api-online).

O `npm install` só é necessário na primeira vez e quando o `package.json` mudar. Para encerrar, use `Ctrl+C` em cada terminal.

| Mensagem | O que fazer |
|---|---|
| `Não foi possível falar com a API` | A API não está rodando na porta `8080`. Volte ao passo 1 |
| `Usuário ou senha incorretos` | No computador, são `dev` e `dev`. Se não funcionar, a API está no perfil `prd`: encerre-a com `Ctrl+C` e use `.\rodar-api.cmd` |

## 🐘 Usar o banco da Railway (perfil `prd`)

O perfil `prd` usa PostgreSQL. O passo a passo abaixo conecta a aplicação, rodando no seu computador, a um banco criado na [Railway](https://railway.app/). Antes, siga o passo 1 de [Rodar no computador](#-rodar-no-computador-perfil-dev), para ter o Java.

Os passos 1, 2 e 3 são feitos só na primeira vez. No dia a dia, basta o passo 4.

### 1. Ative o acesso público do banco (TCP Proxy)

O endereço que termina em `.railway.internal` só funciona dentro da Railway. Para conectar do seu computador, é preciso um endereço público:

 1. No projeto da Railway, abra o serviço do **Postgres** e vá em **Settings → Networking**.
 2. Em **Public Networking**, adicione um **TCP Proxy** com a porta `5432`.
 3. Aplique a mudança (**Deploy**), se a Railway pedir.
 4. Copie o endereço gerado, parecido com `exemplo.proxy.rlwy.net:12345`.

Se preferir usar a [CLI da Railway](https://docs.railway.com/guides/cli), rode os comandos abaixo e copie o `endpoint` exibido (troque `Postgres` se o seu serviço tiver outro nome):

```shell
railway login
railway link
railway tcp-proxy create --port 5432 --service Postgres --json
```

> **Atenção:** com o TCP Proxy ativo, o banco aceita conexões da internet, protegido por usuário e senha, e o tráfego pode ser cobrado. Remova o TCP Proxy quando não precisar mais dele.

### 2. Crie o arquivo `.env`

Na raiz do projeto, copie o arquivo de exemplo:

```shell
cp .env.example .env
```

O `.env` guarda a senha do banco e não deve ir para o Git (já está no `.gitignore`).

### 3. Preencha o `.env`

| Variável | De onde copiar |
|---|---|
| `PGHOST` | Endereço do TCP Proxy, só a parte **antes** dos dois-pontos |
| `PGPORT` | Endereço do TCP Proxy, só o número **depois** dos dois-pontos |
| `PGDATABASE`, `PGUSER` e `PGPASSWORD` | Variáveis de mesmo nome, na aba **Variables** do Postgres |
| `API_USER` e `API_PASSWORD` | Você escolhe: são o login da API. Use uma senha longa, com pelo menos 12 caracteres |

Exemplo com valores fictícios:

```properties
PGHOST=exemplo.proxy.rlwy.net
PGPORT=12345
PGDATABASE=railway
PGUSER=postgres
PGPASSWORD=sua-senha
API_USER=seu-usuario
API_PASSWORD=uma-senha-longa-da-api
```

 - Não use aspas nem espaços em volta dos valores.
 - Não copie `PGHOST` e `PGPORT` da aba Variables: esses são os endereços internos.
 - No `PGHOST`, coloque só o nome do servidor, e não a URL inteira (`postgresql://...`).

### 4. Mude para o perfil `prd` e teste a conexão

Se a aplicação estiver rodando, encerre-a com `Ctrl+C`. Depois:

Windows (PowerShell):

```powershell
$env:SPRING_PROFILES_ACTIVE = "prd"
mise exec -- .\gradlew.bat bootRun
```

Linux/macOS:

```bash
SPRING_PROFILES_ACTIVE=prd mise exec -- sh ./gradlew bootRun
```

O resultado esperado é `Started Application`. Se o banco estiver vazio, as tabelas são criadas sozinhas nesse momento. Os dados cadastrados ficam salvos no banco da Railway, e os endereços são os mesmos da coluna **Local** em [Endereços](#-endereços-urls).

| Mensagem | O que fazer |
|---|---|
| `Started Application` | Está tudo certo |
| `Schema validation: missing table` ou `missing column` | A conexão está certa, mas as tabelas do banco não são as que o código espera. Veja [Mudar as tabelas do banco](#-mudar-as-tabelas-do-banco-flyway) |
| `JDBC URL invalid port number: ${PGPORT}` | Faltam `PGHOST` ou `PGPORT` no `.env`, ou o arquivo não está na raiz do projeto |
| `Could not resolve placeholder 'API_USER'` ou `'API_PASSWORD'` | Falta o login da API no `.env` |
| `Found non-empty schema(s) "public" but no schema history table` | O banco tem tabelas anteriores ao Flyway, por exemplo de uma cópia de segurança antiga. Inicie uma vez com a variável `SPRING_FLYWAY_BASELINE_ON_MIGRATE=true` e depois remova-a |
| `UnknownHostException` | O `PGHOST` está errado ou é o endereço interno |
| `Connection refused` ou `timed out` | Confira o `PGPORT` e se o TCP Proxy está ativo |
| `password authentication failed` | Confira `PGUSER` e `PGPASSWORD` |

Para voltar ao banco em memória, use o perfil `dev`. No Windows:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
```

## 🧱 Mudar as tabelas do banco (Flyway)

As tabelas são criadas por scripts SQL, na pasta `src/main/resources/db/migration`. Ao iniciar, a aplicação usa o [Flyway](https://documentation.red-gate.com/flyway) para executar, em ordem, os scripts que o banco ainda não recebeu. Isso vale para o H2 e para o PostgreSQL.

Para mudar uma tabela, por exemplo para guardar o e-mail do usuário:

 1. Crie um arquivo com o próximo número e dois sublinhados: `V2__adiciona_email.sql`.
 2. Escreva a mudança nele:

    ```sql
    alter table tb_user add column email varchar(255);
    ```

 3. Faça a mesma mudança na classe Java (nesse exemplo, um campo `email` em `User`).
 4. Rode os [testes](#testes-automatizados) e abra o pull request. O deploy aplica o script no banco da Railway.

> **Atenção:** nunca altere nem apague um script já publicado. Ele não roda de novo no banco que já o recebeu, e a aplicação pode deixar de iniciar. Para corrigir algo, crie um script novo.

## 🚀 Publicar na Railway (deploy)

Depois da configuração inicial, **cada merge na `main` publica a nova versão automaticamente**.

### Configuração inicial (só na primeira vez)

 1. No projeto da Railway, crie o banco: **New → Database → PostgreSQL**.
 2. Adicione a aplicação: **New → GitHub Repo** e escolha este repositório.
 3. No serviço da **aplicação** (não no do Postgres), abra a aba **Variables** e adicione:

    ```text
    SPRING_PROFILES_ACTIVE=prd
    PORT=8080
    PGHOST=${{Postgres.PGHOST}}
    PGPORT=${{Postgres.PGPORT}}
    PGDATABASE=${{Postgres.PGDATABASE}}
    PGUSER=${{Postgres.PGUSER}}
    PGPASSWORD=${{Postgres.PGPASSWORD}}
    API_USER=seu-usuario
    API_PASSWORD=uma-senha-longa-da-api
    ```

    Escolha o `API_USER` e a `API_PASSWORD`, que são o login da API. O resto, copie exatamente assim: a Railway troca cada `${{...}}` pelo valor real. Se o serviço do banco tiver outro nome, troque `Postgres` por ele.
 4. Em **Settings → Networking**, clique em **Generate Domain** para criar o endereço público. Mantenha a rede privada (**Private Networking**) ativa, porque a aplicação a usa para acessar o banco.
 5. Em **Settings → Deploy**, preencha o **Healthcheck Path** com `/actuator/health`.
 6. Aplique as mudanças (**Deploy**). As tabelas são criadas quando a aplicação inicia.

O arquivo `.env` não é usado aqui: ele serve só para o seu computador.

### Troca de versão sem sair do ar

A cada deploy, a Railway consulta o endereço `/actuator/health` da versão nova e só faz a troca quando ele responde que a aplicação e o banco estão funcionando. Se isso não acontecer dentro do tempo limite (5 minutos, por padrão), o deploy falha e a versão anterior continua no ar. Isso depende do **Healthcheck Path**, no passo 5 da configuração inicial.

### Confira se funcionou

 1. No serviço da aplicação, abra **Deployments**. O último deve estar como `SUCCESS` ou **Active**.
 2. Abra o [frontend](https://sdw2023-api-prd.up.railway.app) ou o [Swagger online](https://sdw2023-api-prd.up.railway.app/swagger-ui.html).

Se o deploy falhar, abra os logs dele e procure:

| Mensagem | O que fazer |
|---|---|
| `The connection attempt failed` ou `timed out` | As variáveis apontam para um banco que não responde. Confira se estão como no passo 3 |
| `Could not resolve placeholder 'API_PASSWORD'` | Faltam `API_USER` e `API_PASSWORD` nas variáveis, como no passo 3 |
| `password authentication failed` | Confira `PGUSER` e `PGPASSWORD`, como no passo 3 |
| `Schema validation: missing table` ou `missing column` | Falta um script para a mudança. Veja [Mudar as tabelas do banco](#-mudar-as-tabelas-do-banco-flyway) |

## ✨ Melhorias em relação ao projeto original

Este projeto partiu do código da [Santander Dev Week 2023](https://github.com/falvojr/santander-dev-week-2023) e recebeu estas melhorias:

| Área | Antes | Agora |
|---|---|---|
| **Segurança** | A API online era aberta a qualquer pessoa | Exige usuário e senha, inclusive no Swagger. Veja [Login da API online](#-login-da-api-online) |
| **Cadastro** | Enviar o `id` de um usuário existente o sobrescrevia, e dava para cadastrar sem nome, conta ou cartão | O `id` enviado é ignorado, e os dados obrigatórios são conferidos |
| **Operações** | Só cadastrar e consultar um usuário por vez | Também listar, alterar e excluir. Veja [Testar a API](#-testar-a-api) |
| **Telas** | Só a API, sem telas | Frontend em React com login e todas as operações. Veja [Rodar o frontend](#-rodar-o-frontend-react) |
| **Mensagens de erro** | Vários erros de preenchimento viravam `500` | Cada caso tem o código certo e uma mensagem. Veja [O que cada resposta significa](#o-que-cada-resposta-significa) |
| **Versões** | Spring Boot 3.1, Gradle 7.6 e springdoc 2.1 | Spring Boot 4.2, Gradle 8.14 e springdoc 3.3 |
| **Testes** | 1 teste, que só conferia se a aplicação iniciava | 67 testes, que rodam sozinhos em cada pull request. Veja [Testes automatizados](#testes-automatizados) |
| **Deploy** | A API podia ficar fora do ar durante a troca de versão | A versão nova só entra no ar depois de responder que está funcionando |
| **Tabelas do banco** | Criadas pelo Hibernate, sem registro das mudanças | Criadas por scripts guardados no Git. Veja [Mudar as tabelas do banco](#-mudar-as-tabelas-do-banco-flyway) |
| **Senhas** | Os dados do banco só podiam vir de variáveis de ambiente | Também podem ficar no arquivo `.env`, que não vai para o Git |
| **Rodar no computador** | Java instalado à mão e perfil definido a cada vez | `.\rodar-api.cmd` encontra o Java, instala se faltar e sobe a API |
| **Documentação** | Sem instruções para rodar o projeto | Passo a passo para rodar, testar e publicar |

## 💻 [Link do Figma](https://www.figma.com/file/0ZsjwjsYlYd3timxqMWlbj/SANTANDER---Projeto-Web%2FMobile?type=design&node-id=1421%3A432&mode=design&t=6dPQuerScEQH0zAn-1)

O Figma foi utilizado para a abstração do domínio desta API, sendo útil na análise e projeto da solução.

## Diagrama de Classes (Domínio da API)

```mermaid
classDiagram
  class User {
    -String name
    -Account account
    -Feature[] features
    -Card card
    -News[] news
  }

  class Account {
    -String number
    -String agency
    -Number balance
    -Number limit
  }

  class Feature {
    -String icon
    -String description
  }

  class Card {
    -String number
    -Number limit
  }

  class News {
    -String icon
    -String description
  }

  User "1" *-- "1" Account
  User "1" *-- "N" Feature
  User "1" *-- "1" Card
  User "1" *-- "N" News
```

## IMPORTANTE

Este projeto foi construído com um viés totalmente educacional para a DIO. Por isso, disponibilizamos uma versão mais robusta dele no repositório oficial da DIO:

### [digitalinnovationone/santander-dev-week-2023-api](https://github.com/digitalinnovationone/santander-dev-week-2023-api)

Lá incluímos todas os endpoints de CRUD, além de aplicar boas práticas (uso de DTOs e refinamento na documentação da OpenAPI). Sendo assim, caso queira um desafio/referência mais completa é só acessar 👊🤩

---
---

## 👨🏻‍💻 Contato

<p style="padding-top:5px">
	<img src="https://avatars.githubusercontent.com/u/52001930?s=400&u=fb999c966c5c652a8357cbede4b1112e79cbfe18&v=4" alt="avatar" style="width:96px;height:96px;border-radius:50%;object-fit:cover;">

<p>&nbsp;&nbsp; Wagner Andrade<br>
    &nbsp;&nbsp;
    <a href="https://github.com/wsawebmaster">GitHub</a> &nbsp;|&nbsp;
    <a href="https://www.linkedin.com/in/wsawebmaster">LinkedIn</a> &nbsp;|&nbsp;
<a href="mailto:wsawebmaster@yahoo.com.br">Email</a> &nbsp;|&nbsp;
</p>
