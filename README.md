# Sistema Web de Aluguel de Automóveis

Protótipo acadêmico desenvolvido com React, Spring Boot e MongoDB para gerenciar clientes e, futuramente, pedidos de aluguel.

## 🚧 Status do Projeto

Em desenvolvimento. Atualmente, o sistema possui autenticação por perfil e operações CRUD de clientes.

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
     - [1 Back-end (Spring Boot)](#1-back-end-spring-boot)
     - [2 Front-end (React, Vite)](#2-front-end-react-vite)
  - [Instalação de Dependências](#-instalação-de-dependências)
    - [Front-end (React)](#front-end-react)
    - [Back-end (Spring Boot)](#back-end-spring-boot)
  - [Configuração do MongoDB Atlas](#-configuração-do-mongodb-atlas)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
    - [Terminal 1: Back-end (Spring Boot)](#terminal-1-back-end-spring-boot)
    - [Terminal 2: Front-end (React, Vite)](#terminal-2-front-end-react-vite)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* O sistema ainda não possui uma versão publicada; siga as instruções de execução local abaixo.
* [Diagrama de classes](./artifacts/Diagrama_de_classes.jpg) e [diagrama de pacotes](./artifacts/Diagrama_de_Pacotes.jpg).

---

## 📝 Sobre o Projeto
Aplicação web acadêmica para apoiar o cadastro de clientes de um sistema de aluguel de automóveis. O protótipo atual implementa autenticação por perfil e gerenciamento de clientes, usando React, Spring Boot e MongoDB.

- Projeto acadêmico alinhado aos requisitos de gestão de clientes e pedidos de aluguel de automóveis.
- Busca separar interface, regras de negócio e persistência de dados.


O escopo atual é um incremento inicial e ainda não abrange o fluxo completo de pedidos de aluguel.

---

## ✨ Funcionalidades Principais

- Cadastro e login de clientes, com senhas armazenadas usando hash.
- Provisionamento de contas de agente protegido por chave configurada no backend.
- CRUD de clientes e seus rendimentos, limitado a três vínculos por cliente.
- Sessão HTTP com proteção CSRF.
- Clientes acessam somente o próprio perfil; agentes podem consultar e administrar clientes.

Pedidos de aluguel, automóveis, avaliação financeira e contratos de crédito ainda não foram implementados.

---

## 🛠 Tecnologias Utilizadas

Principais ferramentas e tecnologias utilizadas no projeto:

### 💻 Front-end

* **Linguagem:** JavaScript
* **Framework:** React
* **Build Tool:** Vite
* **Componentes:** componentes reutilizáveis em `frontend/src/components`

### 🖥️ Back-end

* **Linguagem:** Java 17+
* **Framework:** Spring Boot
* **Banco de Dados:** MongoDB Atlas
* **Persistência:** Spring Data MongoDB
* **Autenticação:** Spring Security com sessão HTTP e proteção CSRF

### ⚙️ Infraestrutura & DevOps

* **Banco hospedado:** MongoDB Atlas
* **Execução local:** Maven Wrapper e Vite

---

## 🏗 Arquitetura

O backend segue MVC em camadas: controllers expõem a API REST, services aplicam regras de negócio, repositories persistem documentos no MongoDB e models representam os dados. DTOs definem os dados de entrada e saída, e a camada `security` gerencia autenticação e autorização. O React mantém a interface dividida em componentes e concentra chamadas HTTP em `services`.

O fluxo principal é: componente React → serviço HTTP → controller → service → repository → MongoDB. Os diagramas de classes e pacotes estão em [`artifacts/Diagrama_de_classes.jpg`](./artifacts/Diagrama_de_classes.jpg) e [`artifacts/Diagrama_de_Pacotes.jpg`](./artifacts/Diagrama_de_Pacotes.jpg). Devem ser revisados conforme o sistema evoluir; os demais diagramas UML exigidos ainda precisam ser incluídos.

---

## 🔧 Instalação e Execução

### Pré-requisitos
Certifique-se de que o usuário tenha o ambiente configurado.

* **Java JDK:** Versão **17** ou superior (Necessário para o **Back-end Spring Boot**)
* **Node.js:** Versão LTS compatível com Vite 8
* **Gerenciador de Pacotes:** npm
* **MongoDB Atlas** (ou uma instância MongoDB compatível)

---

### 🔑 Variáveis de Ambiente

Crie arquivos `.env` específicos e/ou configure as variáveis de ambiente no seu sistema para cada parte da aplicação.

#### 1 Back-end (Spring Boot)

Crie `backend/.env` (não o versione) com as configurações abaixo:

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | URI completa de conexão com o MongoDB Atlas, incluindo o nome do banco. | `mongodb+srv://usuario:senha@cluster.mongodb.net/aluguel_automoveis?...` |
| `AGENT_REGISTRATION_KEY` | Chave privada exigida para provisionar contas de agente. | `uma-chave-longa-e-privada` |

A autenticação usa sessão HTTP e proteção CSRF. O cadastro público cria somente contas de cliente. Para provisionar um agente, configure `AGENT_REGISTRATION_KEY` e informe essa chave na opção **Provisionar agente**. As senhas são armazenadas com hash; nunca coloque credenciais reais no README ou no GitHub.

#### 2 Front-end (React, Vite)

O frontend não requer variáveis de ambiente para execução local. Durante o desenvolvimento, o Vite encaminha as chamadas `/api` para o backend em `http://localhost:8080`.

As cidades são carregadas da API de localidades do IBGE após a seleção do estado; é necessária conexão com a internet para preencher essa lista.

### 📦 Instalação de Dependências

Clone o repositório e instale as dependências.

1.  **Clone o Repositório:**

```bash
git clone https://github.com/OPedroHAF/Trabalho-Pratico-2.git
cd Trabalho-Pratico-2
```

2.  **Instale as Dependências (Monorepo):**

Instale as dependências do frontend com npm. O Maven Wrapper do backend baixa/resolve as dependências automaticamente.

#### Front-end (React)

Acesse a pasta do Front-end e instale as dependências do Node.js:

```bash
cd frontend
npm install
cd ..
```

#### Back-end (Spring Boot)

O backend usa Maven. No Windows, execute:

```powershell
cd backend
.\mvnw.cmd test
cd ..
```

---

### 💾 Configuração do MongoDB Atlas

O backend usa MongoDB. Crie `backend/.env` com `MONGODB_URI` apontando para o cluster e incluindo o nome do banco, por exemplo `aluguel_automoveis`. As coleções do MongoDB são criadas quando os primeiros documentos são salvos; não há migrações SQL.

Não versione o `.env` nem compartilhe a URI, pois ela contém credenciais.
---

### ⚡ Como Executar a Aplicação
Execute a aplicação em modo de desenvolvimento em **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

Inicie a API Spring Boot. Ela se conectará ao MongoDB usando `MONGODB_URI` definido em `backend/.env`.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
🚀 *O Back-end estará disponível em **http://localhost:8080**.*

---

#### Terminal 2: Front-end (React, Vite)

Inicie o servidor de desenvolvimento do Front-end.

```bash
cd frontend
npm run dev
```
🎨 *O Front-end estará disponível em **http://localhost:5173**.*

---

## 🚀 Deploy
O deploy ainda não está configurado. Para produção, será necessário hospedar o backend e frontend e configurar a comunicação entre eles, além de definir `MONGODB_URI` e `AGENT_REGISTRATION_KEY` como variáveis seguras no provedor.

---

## 📂 Estrutura de Pastas

Pastas e arquivos principais do projeto:

```
.
├── .gitignore                   # Arquivos ignorados pelo Git.
├── README.md                    # 📘 Documentação principal do projeto.
├── LICENSE                      # ⚖️ Licença do projeto.
├── artifacts/                   # Diagramas de classes e pacotes.
│
├── /frontend                    # 📁 Aplicação React
│   ├── src/components/          # Componentes React.
│   ├── src/services/            # Chamadas à API.
│   ├── src/App.jsx              # Composição principal da interface.
│   ├── vite.config.js           # Proxy de desenvolvimento para o backend.
│   └── package.json             # Dependências e scripts.
│
├── /backend                     # 📁 Aplicação Spring Boot
│   ├── src/main/java/com/trabalho_pratico/backend/
│   │   ├── controller/           # Endpoints REST.
│   │   ├── service/              # Regras de negócio.
│   │   ├── repository/           # Persistência MongoDB.
│   │   ├── model/                # Modelos de domínio.
│   │   ├── dto/                  # Objetos de entrada e saída.
│   │   ├── security/             # Autenticação e autorização.
│   │   └── config/               # Configurações do backend.
│   ├── src/main/resources/application.properties
│   ├── src/test/java/            # Testes automatizados.
│   ├── .env                      # Configuração local, não versionada.
│   ├── pom.xml
│   └── mvnw.cmd                  # Maven Wrapper para Windows.
```

---

## 🎥 Demonstração

Ainda não há capturas de tela versionadas nem uma demonstração online. Para executar e testar a interface, siga as instruções locais em **Instalação e Execução**.

---

## 🧪 Testes

### Backend

Execute os testes automatizados do backend a partir da pasta `backend`:

```powershell
.\mvnw.cmd test
```

### Frontend

O frontend ainda não possui testes automatizados. Para verificar estilo e build:

```powershell
cd frontend
npm run lint
npm run build
```

---

## 🔗 Documentações utilizadas

* [React](https://react.dev/)
* [Vite](https://vite.dev/guide/)
* [Spring Boot](https://docs.spring.io/spring-boot/index.html)
* [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
* [Spring Security](https://docs.spring.io/spring-security/reference/)

---

## 👥 Autores

Preencha esta seção com os nomes e perfis dos integrantes do grupo.

---

## 🤝 Contribuição

Para contribuir, crie uma branch para a alteração, implemente e teste a mudança e abra um Pull Request.

1.  Faça um `fork` do projeto.
2.  Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3. Commit suas mudanças (`git commit -m 'feat: Adiciona nova funcionalidade X'`). **(Utilize [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/))**
4.  Faça o `push` para a branch (`git push origin feature/minha-feature`).
5.  Abra um **Pull Request (PR)**.

---

## 🙏 Agradecimentos
Em ambiente acadêmico, citar fontes e inspirações é crucial (integridade acadêmica). Em ambiente profissional, mostra humildade e conexão com a comunidade.

Gostaria de agradecer aos seguintes canais e pessoas que foram fundamentais para o desenvolvimento deste projeto:

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional, estrutura acadêmica e fomento à inovação e boas práticas de engenharia.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pelos valiosos ensinamentos sobre **Arquitetura de Software** e **Padrões de Projeto**.
* [**Fernanda Kipper**](https://www.instagram.com/kipper.dev/) - Pelos valiosos ensinamentos em **Desenvolvimento Web**, **DevOps** e melhores práticas em **Front-end**.
* [**Rodrigo Branas**](https://branas.io/) - Pela didática excepcional em **Clean Architecture** e **Clean Code**.
* [**Código Fonte TV**](https://codigofonte.tv/) - Pelo vasto conteúdo e cobertura de notícias, tutoriais e apoio à comunidade de **Desenvolvimento Web**.

---

## 📄 Licença

Consulte o arquivo [`LICENSE`](./LICENSE) para os termos de uso.

---
