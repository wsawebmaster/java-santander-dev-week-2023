# Railway: banco de dados e deploy

[← Voltar ao README](../README.md)

## 🐘 Usar o banco da Railway (perfil `prd`)

O perfil `prd` usa PostgreSQL. O passo a passo abaixo conecta a aplicação, rodando no seu computador, a um banco criado na [Railway](https://railway.app/). Antes, siga o passo 1 de [Rodar no computador](rodar-no-computador.md#-rodar-no-computador-perfil-dev), para ter o Java.

Os passos 1, 2 e 3 são feitos só na primeira vez. No dia a dia, basta o passo 4.

> **Atenção:** se for o **mesmo banco** da API online, o que você cadastrar, alterar ou excluir no computador também muda online.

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

O resultado esperado é `Started Application`. Se o banco estiver vazio, as tabelas são criadas sozinhas nesse momento. Os dados cadastrados ficam salvos no banco da Railway, e os endereços são os mesmos da coluna **Local** em [Endereços](usar-a-api.md#-endereços-urls).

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
 4. Rode os [testes](rodar-no-computador.md#testes-automatizados) e abra o pull request. O deploy aplica o script no banco da Railway.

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
