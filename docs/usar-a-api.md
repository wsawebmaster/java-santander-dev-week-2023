# Usar a API

[← Voltar ao README](../README.md)

## 🌐 Endereços (URLs)

| | Local (aplicação rodando no computador) | Online (Railway) |
|---|---|---|
| **Endereço base** | `http://localhost:8080` | `https://sdw2023-api-prd.up.railway.app` |
| **Swagger** (página de testes) | http://localhost:8080/swagger-ui.html | https://sdw2023-api-prd.up.railway.app/swagger-ui.html |
| **Cadastrar usuário** (`POST`) | `http://localhost:8080/users` | `https://sdw2023-api-prd.up.railway.app/users` |
| **Consultar usuário** (`GET`) | http://localhost:8080/users/1 | https://sdw2023-api-prd.up.railway.app/users/1 |
| **Documentação em JSON** | http://localhost:8080/v3/api-docs | https://sdw2023-api-prd.up.railway.app/v3/api-docs |
| **Verificação de saúde** (sem login) | http://localhost:8080/actuator/health | https://sdw2023-api-prd.up.railway.app/actuator/health |
| **Frontend** (telas) | http://localhost:5173 (veja [Rodar o frontend](rodar-no-computador.md#-rodar-o-frontend-react)) | https://sdw2023-api-prd.up.railway.app |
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
| `502` (só no online) | A aplicação está fora do ar na Railway. Veja [Publicar na Railway](railway.md#-publicar-na-railway-deploy) |
| Página não abre (só no local) | A aplicação não está rodando no seu computador |
