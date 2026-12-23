# 📂 Santander Dev Week 2023

## 📃 Java RESTful API criada para a Santander Dev Week.

API de contas bancárias fictícias, com telas em React que simulam o aplicativo do banco. É um projeto de estudo, sem vínculo com o Santander. Veja as [telas](#-telas) no final desta página.

## 🌐 Experimente online

Abra **https://sdw2023-api-prd.up.railway.app** e entre com:

| Usuário | Senha |
|---|---|
| `visitante` | `01234567891011` |

O visitante vê as contas e pode trocar a que está em exibição, em **Escolher conta**. Cadastrar, editar, excluir e abrir o Swagger exigem o login de administrador.

## 🚀 Principais Tecnologias

 - **Java 17** e **Spring Boot 4**, com Spring Data JPA e Spring Security
 - **React**, **Vite** e **TypeScript**, na pasta `frontend`
 - **PostgreSQL** online e **H2** no computador, com tabelas versionadas pelo **Flyway**
 - **OpenAPI (Swagger)**, para documentar e testar a API
 - **GitHub Actions**, para os testes, e **Railway**, para o deploy

## 💻 Rodar no computador

No Windows, instale o [mise](https://mise.jdx.dev), que baixa o Java 17, com `winget install jdx.mise`. Para as telas, instale também o [Node.js](https://nodejs.org) 22.12 ou mais novo. Depois, **abra um terminal novo** na raiz do projeto.

 1. Suba a API e espere a mensagem `Started Application`:

    ```powershell
    .\rodar-api.cmd
    ```

 2. Em **outro** terminal, suba as telas:

    ```shell
    cd frontend
    npm install
    npm run dev
    ```

 3. Abra http://localhost:5173 e entre com `dev` / `dev`. O Swagger fica em http://localhost:8080/swagger-ui.html.

O banco começa vazio e os dados se perdem ao encerrar a API. Para Linux/macOS, testes automatizados e problemas comuns, veja [Rodar no computador](docs/rodar-no-computador.md).

## 🧪 Operações da API

| Endereço | O que faz |
|---|---|
| `GET /users` | Lista todos os usuários |
| `GET /users/{id}` | Consulta um usuário |
| `POST /users` | Cadastra um usuário |
| `PUT /users/{id}` | Altera todos os dados de um usuário |
| `DELETE /users/{id}` | Exclui o usuário e os dados dele |

## 📚 Guias

| Guia | O que tem |
|---|---|
| [Usar a API](docs/usar-a-api.md) | Endereços, login, acesso de visitante, exemplos e significado de cada resposta |
| [Rodar no computador](docs/rodar-no-computador.md) | API, telas, testes automatizados e problemas comuns |
| [Railway](docs/railway.md) | Usar o banco online, mudar as tabelas e publicar |

## ✨ Melhorias em relação ao projeto original

Este projeto partiu do código da [Santander Dev Week 2023](https://github.com/falvojr/santander-dev-week-2023) e recebeu:

 - **Telas** em React, com login e todas as operações
 - **Segurança**: login obrigatório para os dados e acesso de visitante só para consulta
 - **Operações** de listar, alterar e excluir, além de cadastrar e consultar
 - **Mensagens de erro** claras e conferência dos dados obrigatórios
 - **Testes automatizados** da API e das telas em cada pull request
 - **Deploy** sem sair do ar e tabelas criadas por scripts guardados no Git
 - **Versões atuais** do Spring Boot, do Gradle e do Swagger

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

## 📸 Telas

Os dados das imagens são fictícios.

| Login | Conta |
|:---:|:---:|
| <img src="docs/imagens/login.png" alt="Tela de login, com os campos usuário e senha" width="300"> | <img src="docs/imagens/conta.png" alt="Tela da conta, com saldo, funcionalidades, cartão e novidades" width="300"> |

### Administração dos dados

Com o login de administrador, dá para escolher a conta em exibição, buscar, cadastrar, editar e excluir.

<img src="docs/imagens/administracao.png" alt="Tela de administração, com a lista de contas e os botões Ver conta, Editar e Excluir" width="800">

### Swagger

A documentação da API, onde cada operação pode ser testada pelo navegador.

<img src="docs/imagens/swagger.png" alt="Swagger com a lista de operações da API" width="800">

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
