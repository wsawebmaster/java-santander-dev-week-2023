# 📂 Santander Dev Week 2023

## 📃 Java RESTful API criada para a Santander Dev Week.

## 🚀 Principais Tecnologias
 - **Java 17**: Utilizaremos a versão LTS mais recente do Java para tirar vantagem das últimas inovações que essa linguagem robusta e amplamente utilizada oferece;
 - **Spring Boot 3**: Trabalharemos com a mais nova versão do Spring Boot, que maximiza a produtividade do desenvolvedor por meio de sua poderosa premissa de autoconfiguração;
 - **Spring Data JPA**: Exploraremos como essa ferramenta pode simplificar nossa camada de acesso aos dados, facilitando a integração com bancos de dados SQL;
 - **OpenAPI (Swagger)**: Vamos criar uma documentação de API eficaz e fácil de entender usando a OpenAPI (Swagger), perfeitamente alinhada com a alta produtividade que o Spring Boot oferece;
 - **Railway**: facilita o deploy e monitoramento de nossas soluções na nuvem, além de oferecer diversos bancos de dados como serviço e pipelines de CI/CD.

## Como Executar Localmente

### 1. Instale o Java 17

Com o [mise](https://mise.jdx.dev) instalado e ativado no terminal, rode na raiz do projeto:

```shell
mise install
```

A versão do Java está definida no arquivo `mise.toml`. O Gradle não precisa ser instalado, pois o projeto já inclui o Gradle Wrapper.

### 2. Confira o Java

Abra um terminal na raiz do projeto (no Windows, use o PowerShell 7) e rode:

```shell
java -version
```

Deve aparecer a versão `17`. Se o Java não for encontrado, veja [Problemas comuns](#problemas-comuns).

### 3. Suba a aplicação

Windows (PowerShell):

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
.\gradlew.bat bootRun
```

Linux/macOS:

```bash
SPRING_PROFILES_ACTIVE=dev sh ./gradlew bootRun
```

### 4. Espere a mensagem `Started Application`

Deixe o terminal aberto enquanto usa a aplicação. É normal a barra do Gradle ficar parada em `80% EXECUTING`.

### 5. Abra no navegador

 - **Swagger UI**: http://localhost:8080/swagger-ui.html
 - **Console do H2**: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:sdw2023`, usuário: `sdw2023`, senha em branco)

O perfil `dev` usa um banco H2 em memória: ele começa vazio e os dados são perdidos ao encerrar a aplicação.

### 6. Para encerrar

Use `Ctrl+C` no terminal. Se aparecer `BUILD FAILED` nesse momento, pode ignorar: é só o Gradle avisando que a aplicação foi interrompida.

### Problemas comuns

| Mensagem | O que fazer |
|---|---|
| `JAVA_HOME is not set` ou `java` não é reconhecido | O terminal foi aberto antes da instalação do mise, ou o mise não está ativado nele. Feche todas as janelas do editor (VS Code, por exemplo) e abra de novo. No Windows, também dá para corrigir só o terminal atual com os comandos abaixo |
| `gradlew.bat` não é reconhecido | Entre na raiz do projeto e use `.\` antes do nome |
| `Port 8080 was already in use` | A porta já está em uso, talvez por outra cópia da aplicação. Encerre-a com `Ctrl+C` no terminal dela |
| `Failed to configure a DataSource` | Defina o perfil `dev` no mesmo terminal em que vai rodar o `bootRun` |

Para atualizar o terminal atual no Windows (PowerShell 7, com o mise ativado no `$PROFILE`):

```powershell
$env:Path = [Environment]::GetEnvironmentVariable('Path','Machine') + ';' + [Environment]::GetEnvironmentVariable('Path','User')
. $PROFILE
```

### Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| `POST` | `/users` | Cria um usuário |
| `GET` | `/users/{id}` | Busca um usuário pelo ID |

Exemplo de corpo para o `POST /users`:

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

### Testes

Windows (PowerShell):

```powershell
.\gradlew.bat test
```

Linux/macOS:

```bash
sh ./gradlew test
```

### Perfil de produção

O perfil `prd` usa PostgreSQL. O passo a passo abaixo conecta a aplicação, rodando no seu computador, a um banco criado na [Railway](https://railway.app/).

#### 1. Ative o acesso público do banco (TCP Proxy)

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

#### 2. Crie o arquivo `.env`

Na raiz do projeto, copie o arquivo de exemplo:

```shell
cp .env.example .env
```

O `.env` guarda a senha do banco e não deve ir para o Git (já está no `.gitignore`).

#### 3. Preencha o `.env`

| Variável | De onde copiar |
|---|---|
| `PGHOST` | Endereço do TCP Proxy, só a parte **antes** dos dois-pontos |
| `PGPORT` | Endereço do TCP Proxy, só o número **depois** dos dois-pontos |
| `PGDATABASE`, `PGUSER` e `PGPASSWORD` | Variáveis de mesmo nome, na aba **Variables** do Postgres |

Exemplo com valores fictícios:

```properties
PGHOST=exemplo.proxy.rlwy.net
PGPORT=12345
PGDATABASE=railway
PGUSER=postgres
PGPASSWORD=sua-senha
```

 - Não use aspas nem espaços em volta dos valores.
 - Não copie `PGHOST` e `PGPORT` da aba Variables: esses são os endereços internos.
 - No `PGHOST`, coloque só o nome do servidor, e não a URL inteira (`postgresql://...`).

#### 4. Mude para o perfil `prd` e teste a conexão

Se a aplicação estiver rodando, encerre-a com `Ctrl+C`. Depois:

Windows (PowerShell):

```powershell
$env:SPRING_PROFILES_ACTIVE = "prd"
.\gradlew.bat bootRun
```

Linux/macOS:

```bash
SPRING_PROFILES_ACTIVE=prd sh ./gradlew bootRun
```

Com o banco ainda vazio, o resultado esperado é o erro `Schema-validation: missing table`. Ele indica que **a conexão funcionou** e só faltam as tabelas.

| Mensagem | O que fazer |
|---|---|
| `Schema-validation: missing table` | A conexão está certa. Siga para o passo 5 |
| `Started Application` | A conexão está certa e as tabelas já existem. Pule o passo 5 |
| `JDBC URL invalid port number: ${PGPORT}` | Faltam `PGHOST` ou `PGPORT` no `.env`, ou o arquivo não está na raiz do projeto |
| `UnknownHostException` | O `PGHOST` está errado ou é o endereço interno |
| `Connection refused` ou `timed out` | Confira o `PGPORT` e se o TCP Proxy está ativo |
| `password authentication failed` | Confira `PGUSER` e `PGPASSWORD` |

#### 5. Crie as tabelas (só na primeira vez)

Nesse perfil a aplicação apenas valida as tabelas. Para criá-las, rode uma vez com `update`:

Windows (PowerShell):

```powershell
$env:SPRING_JPA_HIBERNATE_DDLAUTO = "update"
.\gradlew.bat bootRun
```

Linux/macOS:

```bash
SPRING_PROFILES_ACTIVE=prd SPRING_JPA_HIBERNATE_DDLAUTO=update sh ./gradlew bootRun
```

Quando aparecer `Started Application`, encerre com `Ctrl+C`. No Windows, remova também a variável:

```powershell
Remove-Item Env:SPRING_JPA_HIBERNATE_DDLAUTO
```

#### 6. Rode normalmente

Repita o comando do passo 4. Agora deve aparecer `Started Application`, e os dados cadastrados ficam salvos no banco da Railway.

Para voltar ao banco em memória, use o perfil `dev`. No Windows:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
```

#### No deploy

O `.env` não é usado no deploy: configure as variáveis no próprio serviço da aplicação na Railway, com o endereço interno do banco. Variáveis de ambiente sempre têm prioridade sobre o `.env`.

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

Banco de Dados Online PostgreSQL
[Railway](https://railway.app/)
 - New Project
 - Provision PostgreSQL
 - No projeto adicione uma nova Application PRD inserindo as informações do Connect a partir da PGDATABASE
Na primeira vez, crie as tabelas como explicado em [Perfil de produção](#perfil-de-produção), sem precisar alterar o application-prd.yml

Deploy da API na Nuvem (Railway)
 - +New
 - GitHub Repo
 - Only select repositories
 - Disable Private Networking
 - Generate Domain
 - Settings
 - Shared Variables
   - SPRING_PROFILES_ACTIVE     prd
   
Nas configurações vá em variables e adicione as informações de acesso ao banco mais PORT=8080



---
---
## 📧 Contato
[LinkedIn](https://www.linkedin.com/in/wsawebmaster/)

wsawebmaster@yahoo.com.br
