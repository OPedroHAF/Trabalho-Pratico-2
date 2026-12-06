# Sistema Web de Aluguel de Automóveis

Aplicação web acadêmica desenvolvida com React, Spring Boot e MongoDB para gerenciar clientes, automóveis, pedidos de aluguel, avaliações financeiras e contratos de crédito.

## 🚧 Status do Projeto

Protótipo funcional com autenticação por perfil e fluxos de clientes, automóveis, agentes, pedidos, avaliações e contratos de crédito.

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
  - [Estados e regras dos pedidos](#estados-e-regras-dos-pedidos)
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
  - [Dados de exemplo](#dados-de-exemplo)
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
* Aplicação ainda sem publicação online; detalhes de execução local estão na seção **Instalação e Execução**.
* Modelagem inicial: [diagrama de classes](./artifacts/Diagrama_de_classes.jpg) e [diagrama de pacotes](./artifacts/Diagrama_de_Pacotes.jpg).
* Modelagem final: [casos de uso](./artifacts/diagrama-casos-de-uso.puml), [classes](./artifacts/diagrama-de-classes-final.puml), [pacotes](./artifacts/diagrama-de-pacotes-final.puml), [componentes](./artifacts/diagrama-de-componentes.puml), [histórias de usuário](./artifacts/historias-de-usuario.md) e [evolução dos diagramas](./artifacts/evolucao-modelagem.md).

---

## 📝 Sobre o Projeto
Aplicação web acadêmica para apoiar a gestão de pedidos de aluguel de automóveis. O sistema usa React no frontend, Spring Boot em arquitetura MVC no backend e MongoDB para persistência.

- Há três perfis de acesso: cliente, agente e administrador. Agentes podem ser empresas ou bancos.
- Clientes acompanham os próprios pedidos; agentes analisam pedidos; apenas agentes bancários concedem crédito.
- A interface é organizada em componentes e fluxos separados por perfil.

---

## ✨ Funcionalidades Principais

- Cadastro e login de clientes, com senhas armazenadas usando hash.
- Provisionamento de contas de agente protegido por chave configurada no backend.
- CRUD de clientes e rendimentos, com limite de três vínculos por cliente.
- CRUD de automóveis com proprietário identificado como cliente, empresa ou banco.
- CRUD de agentes para administradores, incluindo criação de conta, dados de empresa ou banco e endereço.
- Criação, consulta, edição em análise e cancelamento de pedidos próprios pelo cliente.
- Consulta de pedidos pendentes e avaliação financeira por agentes, com parecer, justificativa, data e agente responsável.
- Criação e manutenção de contratos de crédito por agentes bancários; o pedido associado passa a contrato em execução.
- Consulta de status dos pedidos e dos contratos vinculados pelo cliente.
- Sessão HTTP com proteção CSRF.
- Restrições de acesso por perfil e preservação de registros históricos vinculados.

### Estados e regras dos pedidos

| Estado | Significado |
| :--- | :--- |
| `EM_ANALISE` | Pedido enviado e aguardando avaliação de um agente. |
| `APROVADO` | Pedido aprovado financeiramente. |
| `REPROVADO` | Pedido recusado, com justificativa registrada. |
| `CANCELADO` | Pedido cancelado pelo cliente. |
| `CONTRATO_EM_EXECUCAO` | Pedido aprovado e confirmado para execução contratual; o crédito, quando existente, fica associado ao pedido. |

O cliente só pode consultar e alterar pedidos próprios. A edição é permitida enquanto o pedido está em análise; o cancelamento é permitido enquanto está em análise ou aprovado. Somente agentes avaliam pedidos, e cada avaliação armazena agente, data, parecer e justificativa. Um pedido cancelado não pode ser avaliado nem colocado em execução. Pedidos ativos do mesmo automóvel não podem ocupar períodos sobrepostos.

Contratos de crédito são opcionais, associados a um pedido aprovado e concedidos por um agente do tipo banco. O contrato registra valor financiado, prazo e situação.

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

O backend segue MVC em camadas: controllers expõem a API REST, services aplicam regras de negócio, repositories persistem documentos no MongoDB e models representam os dados. DTOs definem entradas da API, e `security` controla autenticação e autorização. O frontend separa telas em componentes React e concentra chamadas HTTP na camada `services`.

O fluxo principal é: componente React → serviço HTTP → controller → service → repository → MongoDB. Os diagramas iniciais foram preservados como evidência da modelagem inicial. Os diagramas finais de casos de uso, classes, pacotes e componentes, as histórias de usuário e o registro da evolução estão na pasta [`artifacts/`](./artifacts/).

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK:** Versão **17** ou superior (Necessário para o **Back-end Spring Boot**)
* **Node.js:** Versão LTS compatível com Vite 8
* **Gerenciador de Pacotes:** npm
* **MongoDB Atlas** (ou uma instância MongoDB compatível)

---

### 🔑 Variáveis de Ambiente

As configurações podem ser fornecidas por arquivos locais de ambiente ou por variáveis definidas no sistema.

#### 1 Back-end (Spring Boot)

O backend utiliza as seguintes variáveis de ambiente:

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | URI completa de conexão com o MongoDB Atlas, incluindo o nome do banco. | `mongodb+srv://usuario:senha@cluster.mongodb.net/aluguel_automoveis?...` |
| `AGENT_REGISTRATION_KEY` | Chave privada exigida para provisionar contas de agente. | `uma-chave-longa-e-privada` |
| `ADMIN_EMAIL` | E-mail da conta administradora inicial. | `admin@exemplo.com` |
| `ADMIN_PASSWORD` | Senha da conta administradora inicial (mínimo 12 caracteres). | Mínimo de 12 caracteres |

A autenticação utiliza sessão HTTP e proteção CSRF. O cadastro público cria somente contas de cliente. Quando `ADMIN_EMAIL` e `ADMIN_PASSWORD` estão configurados, o backend cria a conta administradora na inicialização, disponível pela opção **Entrar**. A senha administrativa deve ter pelo menos 12 caracteres. Se a conta já existir, a inicialização não altera a senha armazenada. Administradores podem criar contas de agentes pela seção **Agentes**; o cadastro público opcional de agentes requer `AGENT_REGISTRATION_KEY`. As senhas são armazenadas com hash; credenciais reais não fazem parte deste documento.

#### 2 Front-end (React, Vite)

O frontend não requer variáveis de ambiente para execução local. Durante o desenvolvimento, o Vite encaminha as chamadas `/api` para o backend em `http://localhost:8080`.

As cidades são carregadas da API de localidades do IBGE após a seleção do estado; é necessária conexão com a internet para preencher essa lista.

### 📦 Instalação de Dependências

Clonagem do repositório e instalação das dependências:

1.  **Clonagem do Repositório:**

```bash
git clone https://github.com/OPedroHAF/Trabalho-Pratico-2.git
cd Trabalho-Pratico-2
```

2.  **Instalação das Dependências:**

As dependências do frontend são instaladas com npm. O Maven Wrapper baixa as dependências do backend automaticamente.

#### Front-end (React)

Comando para instalar as dependências do frontend:

```bash
cd frontend
npm install
cd ..
```

#### Back-end (Spring Boot)

Comando para executar os testes do backend no Windows:

```powershell
cd backend
.\mvnw.cmd test
cd ..
```

---

### 💾 Configuração do MongoDB Atlas

O backend utiliza MongoDB. `MONGODB_URI` deve apontar para o cluster e incluir o nome do banco, por exemplo `aluguel_automoveis`. As coleções são criadas quando os primeiros documentos são salvos; não há migrações SQL.
---

### Dados de exemplo

Não há carga automática de dados. Para preparar uma demonstração:

1. Configure a conta administradora inicial ou crie uma conta de cliente pela tela de cadastro.
2. Entre como administrador e cadastre agentes, incluindo ao menos um agente bancário.
3. Entre como agente ou administrador e cadastre automóveis com um proprietário existente.
4. Entre como cliente e crie pedidos; use uma conta de agente para avaliá-los.
5. Para demonstrar crédito, entre com a conta do agente bancário e crie um contrato para um pedido aprovado.

### ⚡ Como Executar a Aplicação
A execução local em modo de desenvolvimento utiliza **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

Comando de inicialização da API Spring Boot, conectada ao MongoDB pela variável `MONGODB_URI`:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
🚀 *O Back-end estará disponível em **http://localhost:8080**.*

---

#### Terminal 2: Front-end (React, Vite)

Comando de inicialização do servidor de desenvolvimento do frontend:

```bash
cd frontend
npm run dev
```
🎨 *O Front-end estará disponível em **http://localhost:5173**.*

---

## 🚀 Deploy
O deploy em produção ainda não está configurado. A publicação requer hospedagem do backend e frontend, configuração da comunicação entre eles e definição de `MONGODB_URI`, `AGENT_REGISTRATION_KEY`, `ADMIN_EMAIL` e `ADMIN_PASSWORD` no ambiente de execução.

---

## 📂 Estrutura de Pastas

Pastas e arquivos principais do projeto:

```
.
├── .gitignore                   # Arquivos ignorados pelo Git.
├── README.md                    # 📘 Documentação principal do projeto.
├── LICENSE                      # ⚖️ Licença do projeto.
├── artifacts/                   # Modelagem inicial, final e histórias de usuário.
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

A aplicação pode ser demonstrada localmente seguindo as instruções de execução. Ainda não há publicação em ambiente de produção nem capturas de tela neste repositório.

## 📌 Funcionalidades pendentes e limitações conhecidas

- O deploy em produção não está configurado; a aplicação é executada localmente para demonstração.
- A interface usa a API de localidades do IBGE para carregar municípios, portanto esse recurso depende de conexão com a internet.
- O frontend ainda não possui uma suíte de testes automatizados; a validação disponível inclui lint e build de produção.

---

## 🧪 Testes

### Backend

Os testes automatizados do backend são executados a partir da pasta `backend`:

```powershell
.\mvnw.cmd test
```

### Frontend

Os comandos de lint e build são:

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

Projeto desenvolvido individualmente por [OPedroHAF](https://github.com/OPedroHAF).

---

## 🤝 Contribuição

Contribuições externas são organizadas em branches dedicadas e submetidas por Pull Request. O histórico do projeto adota o padrão [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).

---

## 🙏 Agradecimentos
Pessoas e instituições reconhecidas pelo apoio e pelos materiais de referência:

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional, estrutura acadêmica e fomento à inovação e boas práticas de engenharia.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pelos valiosos ensinamentos sobre **Arquitetura de Software** e **Padrões de Projeto**.
* [**Fernanda Kipper**](https://www.instagram.com/kipper.dev/) - Pelos valiosos ensinamentos em **Desenvolvimento Web**, **DevOps** e melhores práticas em **Front-end**.
* [**Rodrigo Branas**](https://branas.io/) - Pela didática excepcional em **Clean Architecture** e **Clean Code**.
* [**Código Fonte TV**](https://codigofonte.tv/) - Pelo vasto conteúdo e cobertura de notícias, tutoriais e apoio à comunidade de **Desenvolvimento Web**.

---

## 📄 Licença

Os termos de uso e distribuição estão definidos no arquivo [`LICENSE`](./LICENSE).

---
