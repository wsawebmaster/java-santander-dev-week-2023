# Rodar no computador

[← Voltar ao README](../README.md)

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

Abra o Swagger em http://localhost:8080/swagger-ui.html e siga [Testar a API](usar-a-api.md#-testar-a-api).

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
| `JAVA_HOME is not set` ou `java` não é reconhecido | Use `.\rodar-api.cmd`, que encontra o Java sozinho. Nos outros comandos, comece com `mise exec --`, como nos exemplos deste guia |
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

O deploy publica as telas junto com a API, em https://sdw2023-api-prd.up.railway.app. Online, entre com o [login da API](usar-a-api.md#-login-da-api-online).

O `npm install` só é necessário na primeira vez e quando o `package.json` mudar. Para encerrar, use `Ctrl+C` em cada terminal.

| Mensagem | O que fazer |
|---|---|
| `Não foi possível falar com a API` | A API não está rodando na porta `8080`. Volte ao passo 1 |
| `Usuário ou senha incorretos` | No computador, são `dev` e `dev`. Se não funcionar, a API está no perfil `prd`: encerre-a com `Ctrl+C` e use `.\rodar-api.cmd` |
