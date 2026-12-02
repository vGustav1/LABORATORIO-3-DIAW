# Arquitetura

## Visão geral dos componentes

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

| Camada | Pacote | Responsabilidade |
| --- | --- | --- |
| Apresentação | `frontend/src` | Telas de cada perfil, formulários e avisos de sucesso ou erro. |
| API | `controller`, `dto` | Endpoints REST e validação dos dados recebidos (Bean Validation). |
| Segurança | `config/SecurityConfig` | Login por usuário e senha (HTTP Basic), senhas com BCrypt e acesso por perfil. |
| Regras de negócio | `service`, `model` | Período de matrículas, limites 4 + 2, 60 vagas, mínimo de 3 alunos e cobrança. |
| Persistência | `repository` | Consultas ao MongoDB com Spring Data. |
| Erros | `exception` | Respostas de erro no formato `{"mensagem": "..."}`. |

## Sequência: realizar matrícula (UC10)

```mermaid
sequenceDiagram
    actor Aluno
    participant Front as Front-end
    participant Controller as AreaAlunoController
    participant Service as MatriculaService
    participant Matriculas as MatriculaRepository
    participant Ofertas as OfertaDisciplinaRepository
    participant Cobranca as CobrancaService

    Aluno->>Front: escolhe a disciplina e o tipo (1ª opção ou optativa)
    Front->>Controller: POST /api/aluno/matriculas
    Controller->>Service: matricular(alunoId, dados)
    Service->>Service: período aberto? já matriculado?
    Service->>Matriculas: countByAlunoIdAndCurriculoIdAndTipo
    Service->>Matriculas: countByOfertaId
    alt passou do limite 4 + 2 ou disciplina com 60 alunos
        Service-->>Controller: RegraNegocioException
        Controller-->>Front: 400 {"mensagem": "..."}
    else pode matricular
        Service->>Matriculas: save(matricula)
        Service->>Ofertas: save(oferta com totalInscritos recontado)
        Service->>Cobranca: notificar(alunoId, curriculo)
        Service-->>Controller: Matricula
        Controller-->>Front: 201 Created
    end
```

O cancelamento (UC11) segue o mesmo caminho: confere se a matrícula é do aluno e se o período está
aberto, apaga a matrícula, reconta os inscritos e notifica o sistema de cobranças.

## Sequência: encerrar período de matrículas (UC08)

```mermaid
sequenceDiagram
    actor Secretaria
    participant Service as CurriculoService
    participant Oferta as OfertaDisciplina
    participant Cobranca as CobrancaService

    Secretaria->>Service: encerrarPeriodo(curriculoId)
    Service->>Service: já encerrado? período ainda não começou?
    loop cada disciplina ofertada
        Service->>Service: conta as matrículas da disciplina
        Service->>Oferta: encerrar(inscritos)
        Note over Oferta: 3 ou mais alunos: ATIVA<br/>menos de 3 alunos: CANCELADA
    end
    Service->>Service: marca o currículo como encerrado
    loop cada aluno com matrícula no semestre
        Service->>Cobranca: notificar(alunoId, curriculo)
        Note over Cobranca: cobra só as disciplinas que não foram canceladas
    end
```
