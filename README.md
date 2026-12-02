<!-- README baseado no template do Prof. Dr. João Paulo Aramuni (DIAW - PUC Minas) -->

---

# 🎓 Sistema de Matrículas 📚

> [!NOTE]
> Sistema web para a matrícula de alunos em disciplinas da universidade: a secretaria monta o currículo do semestre,
> os alunos se matriculam durante o período de matrículas, os professores acompanham suas turmas e o sistema de
> cobranças é notificado automaticamente.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Projeto desenvolvido no <b>Laboratório 03</b> da disciplina <b>Desenvolvimento e Integração de Aplicações Web (DIAW)</b>
        do curso de <b>Engenharia de Software da PUC Minas</b>. A aplicação informatiza o processo de matrículas descrito no
        enunciado: a <i>secretaria</i> mantém cursos, disciplinas, professores e alunos e gera o currículo de cada semestre;
        os <i>alunos</i> escolhem até <b>4 disciplinas obrigatórias</b> e <b>2 optativas</b>; cada disciplina aceita no máximo
        <b>60 alunos</b> e só acontece se tiver pelo menos <b>3 matriculados</b> ao final do período; os <i>professores</i>
        consultam os alunos de cada disciplina. Todo acesso exige <b>login com usuário e senha</b>.
      </div>
    </td>
    <td>
      <div>
        <img src="frontend/public/favicon.svg" alt="Logo do Sistema de Matrículas" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

![Versão](https://img.shields.io/badge/Versão-v1.0.0-blue?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.10-007ec6?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.10.2-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-19.3-007ec6?style=for-the-badge&logo=react&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-8.4-007ec6?style=for-the-badge&logo=vite&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB_Atlas-8.0-007ec6?style=for-the-badge&logo=mongodb&logoColor=white)
![Licença](https://img.shields.io/badge/Licença-MIT-007ec6?style=for-the-badge&logo=opensourceinitiative&logoColor=white)

Protótipo funcional concluído: as regras do enunciado estão implementadas no back-end, cobertas por testes
automatizados e acessíveis pelo front-end.

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
  - [Histórias de Usuário](#-histórias-de-usuário)
  - [Diagrama de Casos de Uso](#-diagrama-de-casos-de-uso)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Exemplos de diagramas](#exemplos-de-diagramas)
  - [Endpoints da API](#-endpoints-da-api)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
     - [1 Back-end (Spring Boot)](#1-back-end-spring-boot)
     - [2 Front-end (React, Vite)](#2-front-end-react-vite)
  - [Instalação de Dependências](#-instalação-de-dependências)
    - [Front-end (React)](#front-end-react)
    - [Back-end (Spring Boot)](#back-end-spring-boot)
  - [Inicialização do Banco de Dados (MongoDB Atlas)](#-inicialização-do-banco-de-dados-mongodb-atlas)
    - [Usuários de Demonstração](#usuários-de-demonstração)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
    - [Terminal 1: Back-end (Spring Boot)](#terminal-1-back-end-spring-boot)
    - [Terminal 2: Front-end (React, Vite)](#terminal-2-front-end-react-vite)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
  - [Aplicação Web](#-aplicação-web)
  - [Exemplo de saída no Terminal (para Back-end, API, CLI)](#-exemplo-de-saída-no-terminal-para-back-end-api-cli)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 🌐 **Demo Online:** ainda não publicada. A aplicação é executada localmente (veja [Como Executar a Aplicação](#-como-executar-a-aplicação)).
  > 💻 **Descrição:** o back-end roda em `http://localhost:8080`, o front-end em `http://localhost:5173` e o banco no MongoDB Atlas.
* 📖 **Documentação:** [docs/diagramas](docs/diagramas)
  > 📚 **Descrição:** diagramas de [casos de uso](docs/diagramas/casos-de-uso.md), de [classes](docs/diagramas/diagrama-de-classes.md) e de [arquitetura](docs/diagramas/arquitetura.md) (com os diagramas de sequência), escritos em [Mermaid](https://mermaid.js.org/) e renderizados pelo próprio GitHub.

---

## 📝 Sobre o Projeto

A universidade precisava informatizar o processo de matrículas. Antes de cada semestre, a **secretaria** gera o
currículo com as disciplinas que serão oferecidas e o professor responsável por cada uma. Durante o **período de
matrículas**, os **alunos** escolhem as disciplinas que querem cursar (4 como 1ª opção e 2 alternativas) e podem cancelar
a escolha. Ao final do período, cada disciplina com pelo menos 3 alunos é confirmada e as demais são canceladas.
Depois da matrícula, o **sistema de cobranças** precisa ser avisado do que cobrar de cada aluno, e os **professores**
precisam saber quem está matriculado em suas disciplinas.

O sistema resolve esse fluxo de ponta a ponta:

- **Para a secretaria:** cadastro de cursos, disciplinas, professores e alunos; montagem do currículo do semestre;
  acompanhamento de vagas e encerramento do período com a apuração automática das disciplinas.
- **Para o aluno:** visão clara das disciplinas ofertadas, vagas restantes, limites de 4 + 2 e valor total enviado à cobrança.
- **Para o professor:** lista das disciplinas que leciona e dos alunos matriculados em cada uma.

Por ser um trabalho acadêmico (Laboratório 03 de DIAW), o código foi mantido simples e implementa apenas o que o
enunciado pede. Mesmo assim, segue cuidados básicos: senhas guardadas com hash BCrypt, permissão de cada perfil
conferida no servidor, validação dos dados recebidos e testes automatizados das regras de negócio.

---

## ✨ Funcionalidades Principais

- 🔐 **Login obrigatório:** usuário e senha para alunos, professores e secretaria; cada perfil só acessa suas telas e endpoints.
- 🗂️ **Cadastros da secretaria:** cursos (nome e créditos), disciplinas (curso, créditos e valor), professores e alunos.
- 📅 **Currículo do semestre:** semestre no formato `AAAA/S`, período de matrículas e disciplinas ofertadas com professor.
- 📝 **Matrícula do aluno:** até 4 disciplinas obrigatórias (1ª opção) e 2 optativas (alternativas) por semestre.
- 🚦 **Limite de 60 alunos:** ao atingir 60 inscritos a disciplina fica **lotada** e as inscrições se encerram.
- ❌ **Cancelamento:** permitido apenas durante o período de matrículas; a vaga é liberada na hora.
- ✅ **Encerramento do período:** disciplinas com 3 ou mais alunos ficam **ativas**; as demais são **canceladas**.
- 💳 **Integração com o sistema de cobranças:** notificado a cada matrícula, cancelamento e encerramento, cobrando só disciplinas que vão acontecer.
- 👩‍🏫 **Área do professor:** disciplinas lecionadas e alunos matriculados em cada uma.
- ♿ **Interface acessível:** rótulos em todos os campos, navegação por teclado com foco visível e avisos de sucesso ou erro em todas as ações.

### 👤 Histórias de Usuário

| ID | História | Critérios de aceitação |
| --- | --- | --- |
| HU01 | Como **usuário** (aluno, professor ou secretaria), quero **entrar com usuário e senha**, para acessar apenas as funções do meu perfil. | • Credenciais inválidas exibem uma mensagem genérica, sem revelar se o usuário existe.<br>• A senha é armazenada somente como hash (BCrypt).<br>• Um perfil não acessa telas nem endpoints de outro perfil (HTTP 403).<br>• O usuário continua conectado até clicar em **Sair** ou fechar a aba. |
| HU02 | Como **secretaria**, quero **manter os cursos**, para registrar nome e número de créditos de cada curso. | • O nome é obrigatório e os créditos são maiores que zero.<br>• Não é possível excluir um curso com disciplinas ou alunos cadastrados. |
| HU03 | Como **secretaria**, quero **manter as disciplinas**, para montar o catálogo de cada curso. | • Código único, nome, curso, créditos e valor cobrado são obrigatórios.<br>• Não é possível excluir uma disciplina que já foi ofertada em um currículo. |
| HU04 | Como **secretaria**, quero **manter os professores**, para vinculá-los às disciplinas ofertadas. | • O usuário de acesso é único e a senha tem de 6 a 72 caracteres.<br>• Na edição, a senha só muda se uma nova for informada.<br>• Não é possível excluir um professor vinculado a disciplinas ofertadas. |
| HU05 | Como **secretaria**, quero **manter os alunos**, para que eles possam se matricular. | • Todo aluno pertence a um curso e possui usuário e senha.<br>• Não é possível excluir um aluno que tem matrículas. |
| HU06 | Como **secretaria**, quero **gerar o currículo do semestre** e definir o período de matrículas, para disponibilizar as disciplinas aos alunos. | • Existe um único currículo por semestre (`AAAA/1` ou `AAAA/2`).<br>• A data final do período não pode ser anterior à inicial.<br>• Cada disciplina é ofertada uma única vez por semestre, com um professor responsável.<br>• Uma disciplina com alunos matriculados não pode ser removida do currículo.<br>• Depois do encerramento, o currículo não pode mais ser alterado. |
| HU07 | Como **aluno**, quero **me matricular nas disciplinas ofertadas**, para cursá-las no semestre. | • Só é possível durante o período de matrículas.<br>• No máximo 4 obrigatórias (1ª opção) e 2 optativas por semestre.<br>• Disciplina com 60 alunos não aceita novas inscrições.<br>• O aluno não se matricula duas vezes na mesma disciplina.<br>• O sistema de cobranças é notificado após a matrícula. |
| HU08 | Como **aluno**, quero **cancelar uma matrícula**, para trocar de disciplina antes do fim do período. | • Só é possível durante o período de matrículas.<br>• A vaga volta a ficar disponível imediatamente.<br>• A cobrança é atualizada. |
| HU09 | Como **aluno**, quero **ver minhas matrículas do semestre**, para saber em quais disciplinas estou e quanto foi enviado ao sistema de cobranças. | • Mostra disciplina, tipo (1ª opção ou optativa), data e valor de cada matrícula.<br>• Mostra o valor total enviado ao sistema de cobranças.<br>• Permite cancelar cada matrícula enquanto o período estiver aberto. |
| HU10 | Como **secretaria**, quero **encerrar o período de matrículas**, para confirmar as disciplinas que vão acontecer. | • Disciplinas com 3 ou mais alunos ficam ativas; as demais são canceladas.<br>• Não é possível encerrar antes do início do período nem encerrar duas vezes.<br>• Após o encerramento, matrículas e cancelamentos são bloqueados.<br>• O sistema de cobranças recebe apenas as disciplinas ativas de cada aluno. |
| HU11 | Como **professor**, quero **ver os alunos matriculados em cada disciplina** que leciono, para acompanhar minhas turmas. | • O professor só vê as próprias disciplinas.<br>• A lista mostra o nome e o usuário de cada aluno matriculado. |

### 📐 Diagrama de Casos de Uso

```mermaid
flowchart LR
    aluno["«ator»<br/>Aluno"]
    professor["«ator»<br/>Professor"]
    secretaria["«ator»<br/>Secretaria"]

    subgraph sistema["Sistema de Matrículas"]
        direction TB
        UC01(["UC01 · Fazer login"])
        UC02(["UC02 · Manter cursos"])
        UC03(["UC03 · Manter disciplinas"])
        UC04(["UC04 · Manter professores"])
        UC05(["UC05 · Manter alunos"])
        UC06(["UC06 · Gerar currículo do semestre"])
        UC07(["UC07 · Ofertar disciplina no currículo"])
        UC08(["UC08 · Encerrar período de matrículas"])
        UC09(["UC09 · Consultar disciplinas ofertadas"])
        UC10(["UC10 · Matricular-se em disciplina"])
        UC11(["UC11 · Cancelar matrícula"])
        UC12(["UC12 · Consultar minhas matrículas"])
        UC13(["UC13 · Consultar alunos matriculados"])
        UC14(["UC14 · Notificar sistema de cobranças"])
    end

    cobrancas["«ator»<br/>Sistema de Cobranças"]

    aluno --- UC01
    professor --- UC01
    secretaria --- UC01

    secretaria --- UC02
    secretaria --- UC03
    secretaria --- UC04
    secretaria --- UC05
    secretaria --- UC06
    secretaria --- UC07
    secretaria --- UC08

    aluno --- UC09
    aluno --- UC10
    aluno --- UC11
    aluno --- UC12

    professor --- UC13

    UC10 -.->|«include»| UC14
    UC11 -.->|«include»| UC14
    UC08 -.->|«include»| UC14
    UC14 --- cobrancas
```

A descrição de cada caso de uso está em [docs/diagramas/casos-de-uso.md](docs/diagramas/casos-de-uso.md).

---

## 🛠 Tecnologias Utilizadas

As seguintes ferramentas, frameworks e bibliotecas foram utilizados na construção deste projeto. Recomenda-se o uso
das versões listadas (ou superiores) para garantir a compatibilidade.

### 💻 Front-end

* **Framework/Biblioteca:** React 19.3
* **Linguagem/Superset:** JavaScript (ES2023+) com JSX
* **Estilização:** CSS puro com variáveis, fonte Poppins e layout responsivo (sem framework de CSS)
* **Gerenciamento de Estado:** `useState` e `useEffect` do React, sem biblioteca de estado nem de rotas (cada perfil tem uma tela e a secretaria troca de aba pelo menu)
* **Build Tool:** Vite 8.4

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0.10 (Spring Web MVC e Bean Validation)
* **Banco de Dados:** MongoDB Atlas
* **ORM / Query Builder:** Spring Data MongoDB 5
* **Autenticação:** Spring Security 7 com HTTP Basic (usuário e senha) e senhas com BCrypt
* **Gerenciador de Build:** Maven 3.10.2 (Maven Wrapper incluído)

### ⚙️ Infraestrutura & DevOps

* **Cloud:** MongoDB Atlas (cluster gratuito M0)
* **Containerização e CI/CD:** não utilizados; a aplicação é executada localmente
* **Testes:** JUnit 6 e Mockito

---

## 🏗 Arquitetura

O sistema é um **monólito em camadas** com front-end separado (SPA). O React conversa com a API REST do Spring Boot
por JSON, enviando usuário e senha em cada requisição (HTTP Basic); a API confere o perfil, aplica as regras de negócio
e guarda os dados no MongoDB Atlas.

**Principais componentes:**

* **Front-end (React + Vite):** telas de login, aluno, professor e secretaria; chama a API pelo arquivo `api.js`.
* **Spring Security:** confere usuário e senha (BCrypt) e libera cada grupo de rotas só para o perfil certo.
* **Controllers REST:** recebem e devolvem JSON, sem regra de negócio.
* **Services:** regras do enunciado (limites 4 + 2, 60 alunos, período de matrículas, encerramento).
* **CobrancaService:** representa o sistema de cobranças da universidade e é notificado a cada mudança.
* **Repositories:** acesso ao MongoDB com Spring Data.

### Padrões de design adotados

* **Camadas (Controller → Service → Repository):** os controllers só recebem e devolvem JSON; as regras ficam nos services e nas classes do modelo.
* **Regras no modelo:** `Curriculo.getSituacao`, `OfertaDisciplina.encerrar` e `TipoMatricula.getLimite` concentram as regras do período, do mínimo de 3 alunos e dos limites 4 + 2.
* **Validação no servidor:** as entidades usam Bean Validation (`@NotBlank`, `@Size`, `@Pattern`...), e os services copiam apenas os campos permitidos, então o cliente não consegue trocar o perfil ou o id de um registro.
* **Senha nunca sai da API:** o campo `senha` é só de escrita (`@JsonProperty(access = WRITE_ONLY)`).
* **Erros simples:** toda resposta de erro tem o formato `{"mensagem": "..."}`, em português e sem detalhes internos.

### Decisões arquiteturais importantes

* **Login com HTTP Basic:** a API não guarda sessão. O front-end envia usuário e senha em cada requisição e os mantém no `sessionStorage`, que é apagado ao fechar a aba. Foi escolhido por ser o mecanismo mais simples do Spring Security.
* **Contagem de inscritos:** a cada matrícula ou cancelamento, o total de alunos da disciplina é recontado a partir da coleção `matriculas`.
* **Dados copiados na oferta:** a disciplina ofertada guarda código, nome, valor e nome do professor, para as telas não precisarem juntar coleções. Ao editar uma disciplina ou um professor, as cópias são atualizadas.
* **Cancelamento apaga a matrícula:** como o enunciado não pede histórico, a matrícula cancelada é removida e a vaga volta na hora.
* **Sistema de cobranças simulado:** `CobrancaService` representa o sistema da universidade. A cada notificação ele refaz a lista de disciplinas cobradas do aluno no semestre, sem as canceladas.

### Trade-offs e limitações

* O **encerramento do período é manual** (botão da secretaria). Quando a data final passa, o currículo fica como "Aguardando encerramento" até a secretaria confirmar.
* Os limites de **60 alunos** e de **4 + 2** são verificados contando as matrículas antes de gravar. Se duas matrículas chegarem exatamente ao mesmo tempo na última vaga, a disciplina poderia ficar com 61 alunos. Um sistema real precisaria de uma operação atômica no banco.
* O **HTTP Basic** envia a senha em todas as requisições: em produção, a aplicação precisa estar atrás de **HTTPS**. Como o BCrypt é conferido em cada requisição, as respostas ficam um pouco mais lentas.
* Não há **limite de tentativas de login** nem recuperação de senha; a secretaria redefine a senha pelo cadastro.

### Exemplos de diagramas

**Visão geral (macro):**

```mermaid
flowchart LR
    subgraph navegador["Navegador"]
        spa["Front-end<br/>React 19 + Vite"]
    end

    subgraph backend["Back-end · Spring Boot 4 (Java 25)"]
        direction LR
        seguranca["Spring Security<br/>HTTP Basic + BCrypt<br/>acesso por perfil"]
        controllers["Controllers REST<br/>/api/**"]
        services["Services<br/>regras de negócio"]
        cobranca["CobrancaService<br/>(sistema de cobranças simulado)"]
        repositorios["Repositories<br/>Spring Data MongoDB"]
    end

    banco[("MongoDB Atlas")]

    spa -->|"JSON + usuário e senha (HTTP Basic)"| seguranca
    seguranca --> controllers
    controllers --> services
    services --> cobranca
    services --> repositorios
    cobranca --> repositorios
    repositorios --> banco
```

Os demais diagramas estão na pasta [docs/diagramas](docs/diagramas):

| Diagrama | Conteúdo |
| :---: | :--- |
| [**Casos de uso**](docs/diagramas/casos-de-uso.md) | Atores, casos de uso e regras do enunciado atendidas por cada um. |
| [**Classes (modelo de dados)**](docs/diagramas/diagrama-de-classes.md) | Entidades (atributos, métodos e associações) e camada de serviços. |
| [**Arquitetura e sequência**](docs/diagramas/arquitetura.md) | Componentes, camadas e diagramas de sequência da matrícula e do encerramento. |

### 🔌 Endpoints da API

Todas as rotas exigem usuário e senha (HTTP Basic). O front-end confere o login chamando `GET /api/usuario-logado`.

| Perfil | Método e rota | Descrição |
| --- | --- | --- |
| Todos | `GET /api/usuario-logado` | Dados do usuário logado (usado no login). |
| Secretaria | `GET, POST /api/cursos` · `PUT, DELETE /api/cursos/{id}` | Cursos. |
| Secretaria | `GET, POST /api/disciplinas` · `PUT, DELETE /api/disciplinas/{id}` | Disciplinas. |
| Secretaria | `GET, POST /api/professores` · `PUT, DELETE /api/professores/{id}` | Professores. |
| Secretaria | `GET, POST /api/alunos` · `PUT, DELETE /api/alunos/{id}` | Alunos. |
| Secretaria | `GET, POST /api/curriculos` | Listar e gerar currículos (semestre e período de matrículas). |
| Secretaria | `GET, POST /api/curriculos/{id}/ofertas` · `DELETE /api/curriculos/{id}/ofertas/{ofertaId}` | Disciplinas ofertadas no semestre. |
| Secretaria | `POST /api/curriculos/{id}/encerramento` | Encerrar o período de matrículas. |
| Aluno | `GET /api/aluno/curriculos` | Semestres com o período de matrículas aberto. |
| Aluno | `GET /api/aluno/ofertas` | Disciplinas ofertadas nesses semestres. |
| Aluno | `GET, POST /api/aluno/matriculas` · `DELETE /api/aluno/matriculas/{id}` | Listar, realizar e cancelar matrículas. |
| Professor | `GET /api/professor/disciplinas` | Disciplinas que o professor leciona. |
| Professor | `GET /api/professor/disciplinas/{ofertaId}/alunos` | Alunos matriculados na disciplina. |

Códigos de erro: `400` dados inválidos ou regra de negócio violada, `401` usuário ou senha inválidos, `403` perfil
sem permissão e `404` registro não encontrado.

---

## 🔧 Instalação e Execução

### Pré-requisitos
Certifique-se de que o ambiente esteja configurado.

* **Java JDK:** versão **25** (necessário para o **Back-end Spring Boot**)
* **Node.js:** versão **20.19+** ou **22.12+** (necessário para o **Front-end React** com Vite 8)
* **Gerenciador de Pacotes:** npm (vem junto com o Node.js)
* **MongoDB Atlas:** conta gratuita com um cluster **M0** (o banco fica na nuvem, não é preciso instalar banco na máquina)

---

### 🔑 Variáveis de Ambiente

Cada parte da aplicação tem um arquivo `.env.example` com as variáveis necessárias.

#### 1 Back-end (Spring Boot)

Copie `backend/.env.example` para `backend/.env` e preencha os valores:

```bash
cp backend/.env.example backend/.env    # Windows (PowerShell): Copy-Item backend\.env.example backend\.env
```

O Spring Boot lê esse arquivo automaticamente (`spring.config.import` no `application.properties`) quando é executado
de dentro da pasta `backend`. As mesmas variáveis também podem ser definidas como variáveis de ambiente do sistema.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | String de conexão do MongoDB Atlas. | `mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/` |
| `MONGODB_DATABASE` | Nome do banco de dados. | `sistema_matriculas` |
| `APP_SEED_ENABLED` | `true` cria os dados de demonstração se o banco estiver vazio. | `true` |
| `APP_CORS_ORIGENS` | Endereço do front-end autorizado (só é necessário se o front-end estiver em outro domínio). | `http://localhost:5173` |
| `SERVER_PORT` | Porta onde o Back-end será executado. | `8080` |

> [!IMPORTANT]
> O arquivo `.env` contém a senha do banco: ele já está no `.gitignore` e **não deve ser versionado**.

#### 2 Front-end (React, Vite)

Em desenvolvimento **não é preciso criar** o `.env` do front-end: o Vite repassa as chamadas a `/api` para
`http://localhost:8080` (veja `frontend/vite.config.js`). A variável só é usada quando a API fica em outro endereço.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | URL base do Back-end Spring Boot. Deixe **vazio** em desenvolvimento. | `https://minha-api.exemplo.com` |

> **Obs:** em projetos **Vite**, as variáveis precisam começar com `VITE_` para ficarem disponíveis no código do front-end.

---

### 📦 Instalação de Dependências

Clone o repositório e instale as dependências.

1. **Clone o Repositório:**

```bash
git clone <URL_DO_REPOSITÓRIO>
cd <pasta-do-projeto>
```

2. **Instale as Dependências:**

O projeto tem duas partes, então as dependências são instaladas separadamente: o Front-end com o **npm** e o Back-end
com o **Maven Wrapper** (`mvnw`), que já vem no projeto e baixa o Maven sozinho.

#### Front-end (React)

```bash
cd frontend
npm install
cd .. # Retorna para a raiz
```

#### Back-end (Spring Boot)

```bash
cd backend
./mvnw clean install    # Windows: .\mvnw.cmd clean install
cd ..
```

---

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)

O projeto utiliza o **MongoDB Atlas**, então não é preciso instalar nem rodar um banco na máquina.

1. Crie uma conta em [mongodb.com/atlas](https://www.mongodb.com/atlas) e um cluster gratuito (**M0**).
2. Em **Database Access**, crie um usuário do banco com senha.
3. Em **Network Access**, libere o seu IP (**Add Current IP Address**).
4. Em **Connect → Drivers**, copie a string de conexão e cole em `MONGODB_URI` no `backend/.env`, trocando
   `<db_password>` pela senha do usuário. Se a senha tiver caracteres especiais (`@ : / ? #`), use URL encoding.

**Não há migrações:** as coleções e os índices (inclusive os índices únicos) são criados automaticamente na primeira
execução do back-end. Com `APP_SEED_ENABLED=true` e o banco vazio, os dados de demonstração também são criados.

#### Usuários de Demonstração

O seed cria dois cursos, nove disciplinas, um currículo do próximo semestre com o **período de matrículas aberto**
(de 2 dias atrás até daqui a 30 dias) e algumas matrículas de exemplo: ES105 começa com 4 alunos e ES106 com 2, para
mostrar uma disciplina ativada e outra cancelada ao encerrar o período. Todos os usuários abaixo usam a senha
**`senha123`** (o usuário é escrito em letras minúsculas).

| Perfil | Usuário | Nome |
| --- | --- | --- |
| Secretaria | `secretaria` | Secretaria Acadêmica |
| Professor | `professor` | Ana Paula Souza |
| Professor | `carlos.lima`, `marina.costa` | Carlos Eduardo Lima, Marina Costa |
| Aluno | `aluno` | Beatriz Rocha |
| Aluno | `bruno.alves`, `camila.ferreira`, `diego.martins`, `eduarda.ribeiro`, `felipe.gomes`, `gabriela.nunes` | — |

> [!WARNING]
> Os dados de demonstração servem apenas para avaliação. Em um ambiente real, use `APP_SEED_ENABLED=false`.

---

### ⚡ Como Executar a Aplicação
Execute a aplicação em modo de desenvolvimento em **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

Inicie a API do Spring Boot. Ela se conecta ao MongoDB Atlas usando o `backend/.env`.

```bash
cd backend
./mvnw spring-boot:run    # Windows: .\mvnw.cmd spring-boot:run
```
🚀 *O Back-end estará disponível em **http://localhost:8080**.*

---

#### Terminal 2: Front-end (React, Vite)

Inicie o servidor de desenvolvimento do Front-end.

```bash
cd frontend
npm run dev
```
🎨 *O Front-end estará disponível em **http://localhost:5173**. Abra esse endereço e entre com um dos
[usuários de demonstração](#usuários-de-demonstração).*

---

## 🚀 Deploy

1. **Build do Projeto:**
   Execute o build separadamente para os dois artefatos (JAR para o Back-end e arquivos estáticos para o Front-end).

```bash
# 1. Build do Front-end (React/Vite) - gera a pasta frontend/dist com arquivos estáticos
cd frontend
npm run build

# 2. Build do Back-end (Spring Boot/Maven) - gera o .jar executável em backend/target
cd ../backend
./mvnw clean package
```

2. **Configuração do Ambiente de Produção:** defina as variáveis do back-end no provedor (`MONGODB_URI`,
   `APP_SEED_ENABLED=false` e `APP_CORS_ORIGENS` com o domínio do front-end) e `VITE_API_URL` com o endereço da API
   **antes** do build do front-end.

> 🔑 **HTTPS obrigatório:** o login por HTTP Basic envia a senha em cada requisição, então a API precisa ser publicada com HTTPS.

3. **Execução em Produção:**

```bash
# ☕ Back-end Spring Boot (Java JAR)
java -jar backend/target/sistema-matriculas-0.0.1-SNAPSHOT.jar

# 🟢 Front-end: o conteúdo de frontend/dist é servido por qualquer hospedagem de arquivos estáticos
# (Vercel, Netlify, Nginx). Para simular localmente:
npx serve -s frontend/dist
```

---

## 📂 Estrutura de Pastas

```
.
├── .gitignore                       # 🧹 Ignora node_modules, dist, target e arquivos .env.
├── README.md                        # 📘 Documentação principal do projeto.
├── LICENSE                          # ⚖️ Licença MIT.
│
├── /docs                            # 📚 Documentação do projeto
│   ├── /diagramas                   # 📐 Casos de uso, classes e arquitetura (Mermaid).
│   └── /imagens                     # 🖼️ Capturas de tela usadas neste README.
│
├── /frontend                        # 📁 Aplicação React + Vite
│   ├── .env.example                 # 🧩 Variáveis de ambiente do Front-end.
│   ├── index.html                   # 📄 Página que carrega a aplicação React.
│   ├── vite.config.js               # ⚙️ Porta 5173 e proxy de /api para o back-end.
│   ├── package.json                 # 📦 Dependências e scripts.
│   ├── package-lock.json            # 🔒 Lockfile das dependências.
│   ├── /public                      # 🖼️ Logo (favicon.svg).
│   └── /src                         # 📂 Código-fonte React
│       ├── main.jsx                 # 🚀 Ponto de entrada da aplicação.
│       ├── App.jsx                  # 🧭 Topo, menu da secretaria, avisos e escolha da tela pelo perfil.
│       ├── api.js                   # 🔌 Chamadas HTTP, login/sair e o hook useDados.
│       ├── formatar.js              # 🛠️ Formatação de datas, moeda e rótulos.
│       ├── estilo.css               # 🎨 Estilos globais.
│       └── /paginas                 # 📄 Telas da aplicação
│           ├── Login.jsx            # 🔐 Login.
│           ├── Aluno.jsx            # 📝 Matrícula e "Minhas matrículas".
│           ├── Professor.jsx        # 👩‍🏫 Disciplinas do professor e alunos de cada uma.
│           ├── Curriculo.jsx        # 📅 Currículo do semestre e encerramento do período.
│           └── Cadastro.jsx         # 🗂️ Cadastros de cursos, disciplinas, professores e alunos.
│
└── /backend                         # 📁 Aplicação Spring Boot
    ├── .env.example                 # 🧩 Variáveis de ambiente do Back-end.
    ├── mvnw, mvnw.cmd, /.mvn        # 🛠️ Maven Wrapper.
    ├── pom.xml                      # 🛠️ Build e dependências.
    │
    ├── /src/main/java/br/pucminas/matriculas
    │   ├── /config                  # 🔧 Segurança (login e perfis), MongoDB e dados de demonstração.
    │   ├── /controller              # 🎮 Endpoints REST.
    │   ├── /dto                     # ✉️ Dados de entrada da matrícula e da oferta de disciplina.
    │   ├── /exception               # 💥 Exceções de negócio e tratamento de erros.
    │   ├── /model                   # 🧬 Entidades e regras de negócio.
    │   ├── /repository              # 🗄️ Repositórios Spring Data MongoDB.
    │   └── /service                 # ⚙️ Regras de negócio e sistema de cobranças simulado.
    │
    ├── /src/main/resources
    │   └── application.properties   # ⚙️ Configuração (lida do .env ou de variáveis de ambiente).
    │
    └── /src/test/java               # 🧪 Testes unitários (JUnit e Mockito).
```

---

## 🎥 Demonstração

### 🌐 Aplicação Web

Para melhor visualização, as telas principais estão organizadas lado a lado.

| Tela | Captura de Tela |
| :---: | :---: |
| **Login** | **Secretaria: currículo do semestre** |
| <img src="docs/imagens/login.jpg" alt="Tela de login" width="400px"> | <img src="docs/imagens/secretaria-curriculo.jpg" alt="Currículo do semestre com as disciplinas ofertadas" width="400px"> |
| **Aluno: matrícula** | **Aluno: minhas matrículas e total da cobrança** |
| <img src="docs/imagens/aluno-matricula.jpg" alt="Disciplinas ofertadas com contadores 4 + 2" width="400px"> | <img src="docs/imagens/aluno-matriculas.jpg" alt="Tabela de matrículas do aluno com o total enviado ao sistema de cobranças" width="400px"> |
| **Professor: alunos por disciplina** | **Secretaria: período encerrado** |
| <img src="docs/imagens/professor-disciplinas.jpg" alt="Disciplinas do professor com a lista de alunos" width="400px"> | <img src="docs/imagens/secretaria-encerramento.jpg" alt="Currículo encerrado com disciplinas ativas e canceladas" width="400px"> |

### 💻 Exemplo de Saída no Terminal (para Back-end, API, CLI)

Todas as requisições levam usuário e senha (HTTP Basic). No `curl`, isso é feito com a opção `-u`.

> [!TIP]
> No PowerShell use `curl.exe` (o `curl` do Windows PowerShell 5.1 é um apelido para `Invoke-WebRequest`).

#### 1. Demonstração da API (Exemplo com cURL)

Consulta o usuário logado, a mesma chamada que o front-end faz no login:

```bash
curl -u aluno:senha123 http://localhost:8080/api/usuario-logado
```

**Saída Esperada:**
```json
{
  "cursoId": "6b10491a09854d76051bc2d5",
  "id": "6b10491a09854d76051bc2e3",
  "login": "aluno",
  "nome": "Beatriz Rocha",
  "perfil": "ALUNO"
}
```

> Os valores de `id` mudam em cada banco. A senha nunca aparece nas respostas da API.

#### 2. Demonstração de uma regra de negócio

Tenta matricular o aluno em mais uma disciplina obrigatória:

```bash
curl -u aluno:senha123 -X POST http://localhost:8080/api/aluno/matriculas \
     -H "Content-Type: application/json" \
     -d '{"ofertaId": "<id-da-oferta>", "tipo": "OBRIGATORIA"}'
```

**Saída Esperada (HTTP 400, quando o aluno já tem 4 obrigatórias no semestre):**
```json
{
  "mensagem": "Você já escolheu 4 disciplinas obrigatórias (1ª opção) neste semestre, que é o limite."
}
```

---

## 🧪 Testes

### Testes Unitários e de Integração
Para rodar os testes unitários do back-end (eles não precisam de banco de dados):

```bash
cd backend
./mvnw test    # Windows: .\mvnw.cmd test
```

**Saída Esperada:**
```text
[INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

* **Modelo** (`CurriculoTest`, `OfertaDisciplinaTest`): situação do período de matrículas, disciplina lotada com 60 alunos e resultado do encerramento (ativa com 3 ou mais alunos, cancelada com menos).
* **Matrícula** (`MatriculaServiceTest`, com Mockito): matrícula dentro do período, período fechado, matrícula repetida, limites de 4 obrigatórias e 2 optativas, disciplina com 60 alunos, cancelamento, cancelamento depois do encerramento e cancelamento da matrícula de outro aluno.
* **Currículo** (`CurriculoServiceTest`, com Mockito): encerramento do período, encerramento antes do início, encerramento repetido e remoção de disciplina que já tem alunos.

*Ferramentas utilizadas: JUnit 6 e Mockito. O projeto não tem testes de integração.*

### Testes End-to-End (E2E)
O projeto não tem testes E2E automatizados. O fluxo completo foi verificado manualmente no navegador: login dos três
perfis, cadastros, geração do currículo, limites 4 + 2, matrícula, cancelamento, encerramento do período e a cobrança
gravada depois do encerramento. O front-end não tem testes automatizados; o comando abaixo confere que ele compila
sem erros:

```bash
cd frontend
npm run build
```

---

## 🔗 Documentações utilizadas

* 📖 **Framework (Back-end):** [Documentação Oficial do **Spring Boot**](https://docs.spring.io/spring-boot/index.html)
* 📖 **Autenticação (Back-end):** [**Spring Security**: autenticação HTTP Basic](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html)
* 📖 **Banco de Dados:** [**Spring Data MongoDB**](https://docs.spring.io/spring-data/mongodb/reference/) e [primeiros passos no **MongoDB Atlas**](https://www.mongodb.com/docs/atlas/getting-started/)
* 📖 **Framework/Biblioteca (Front-end):** [Documentação Oficial do **React**](https://react.dev/reference/react)
* 📖 **Build Tool (Front-end):** [Guia de Configuração do **Vite**](https://vite.dev/config/)
* 📖 **Testes:** [**JUnit**](https://junit.org/) e [**Mockito**](https://site.mockito.org/)
* 📖 **Diagramas:** [**Mermaid**](https://mermaid.js.org/)
* 📖 **Guia de Estilo:** [**Conventional Commits** (Padrão de Mensagens)](https://www.conventionalcommits.org/pt-br/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 💼 LinkedIn | 📤 Gmail |
|---------|----------|-----------------|-------------|-----------|
| Nome do autor | <div align="center"><img src="https://joaopauloaramuni.github.io/image/aramunilogo.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/usuario"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/usuario"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:usuario@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

> [!TIP]
> 💡 **Dica:** Escolha uma foto profissional, preferencialmente de rosto, evitando imagens com baixa qualidade, filtros excessivos ou elementos distrativos.

---

## 🤝 Contribuição
Guia para contribuições ao projeto.

1. Faça um `fork` do projeto.
2. Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3. Faça commit das mudanças (`git commit -m 'feat: adiciona nova funcionalidade'`). **(Utilize [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/))**
4. Faça o `push` para a branch (`git push origin feature/minha-feature`).
5. Abra um **Pull Request (PR)**.

> [!IMPORTANT]
> 📝 **Regras:** antes de abrir o PR, rode `./mvnw test` no back-end e `npm run build` no front-end.

---

## 🙏 Agradecimentos

Gostaria de agradecer aos seguintes canais e pessoas que foram fundamentais para o desenvolvimento deste projeto:

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional, estrutura acadêmica e fomento à inovação e boas práticas de engenharia.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pelo enunciado do laboratório, pelos ensinamentos de **Desenvolvimento e Integração de Aplicações Web** e pelo template deste README.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](LICENSE)**.

---
