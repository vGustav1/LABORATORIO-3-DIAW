# Diagrama de classes

Os diagramas refletem o código em `backend/src/main/java/br/pucminas/matriculas`.
Getters, setters e construtores foram omitidos, exceto os getters que calculam valores
(`getSituacao`, `isPeriodoAberto`, `isLotada` e `getVagas`), que fazem parte das regras.

No MongoDB as referências entre documentos são guardadas como ids (por exemplo, `cursoId`).
As associações abaixo mostram o relacionamento que cada id representa.

## Modelo (`model`)

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senha
        -Perfil perfil
    }
    class Aluno {
        -String cursoId
    }
    class Professor
    class Secretaria
    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }

    class Curso {
        -String id
        -String nome
        -int creditos
    }
    class Disciplina {
        -String id
        -String codigo
        -String nome
        -int creditos
        -BigDecimal valor
        -String cursoId
    }

    class Curriculo {
        -String id
        -String semestre
        -LocalDate inicioMatriculas
        -LocalDate fimMatriculas
        -boolean encerrado
        +getSituacao() SituacaoPeriodo
        +isPeriodoAberto() boolean
    }
    class SituacaoPeriodo {
        <<enumeration>>
        AGENDADO
        ABERTO
        AGUARDANDO_ENCERRAMENTO
        ENCERRADO
    }

    class OfertaDisciplina {
        +int MAXIMO_ALUNOS = 60$
        +int MINIMO_ALUNOS = 3$
        -String id
        -String curriculoId
        -String semestre
        -String disciplinaId
        -String codigo
        -String nome
        -int creditos
        -BigDecimal valor
        -String professorId
        -String professorNome
        -int totalInscritos
        -StatusOferta status
        +copiarDados(Disciplina disciplina) void
        +copiarDados(Professor professor) void
        +isLotada() boolean
        +getVagas() int
        +encerrar(int inscritos) void
    }
    class StatusOferta {
        <<enumeration>>
        ABERTA
        ATIVA
        CANCELADA
    }

    class Matricula {
        -String id
        -String alunoId
        -String ofertaId
        -String curriculoId
        -TipoMatricula tipo
        -LocalDate data
    }
    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
        -int limite
        +getLimite() int
    }

    class Cobranca {
        -String id
        -String alunoId
        -String curriculoId
        -String semestre
        -List~ItemCobranca~ itens
        -BigDecimal valorTotal
        -LocalDateTime atualizadaEm
        +atualizar(List~ItemCobranca~ itens) void
    }
    class ItemCobranca {
        <<record>>
        String codigo
        String nome
        BigDecimal valor
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Usuario --> Perfil

    Curso "1" o-- "0..*" Disciplina : é formado por
    Aluno "0..*" --> "1" Curso : cursa

    Curriculo "1" *-- "0..*" OfertaDisciplina : oferta
    Curriculo ..> SituacaoPeriodo
    OfertaDisciplina "0..*" --> "1" Disciplina : refere-se a
    OfertaDisciplina "0..*" --> "1" Professor : lecionada por
    OfertaDisciplina --> StatusOferta

    Matricula "0..*" --> "1" Aluno : do aluno
    Matricula "0..60" --> "1" OfertaDisciplina : na disciplina
    Matricula "0..*" --> "1" Curriculo : no semestre
    Matricula --> TipoMatricula

    Cobranca "0..*" --> "1" Aluno : cobrada de
    Cobranca "0..*" --> "1" Curriculo : referente a
    Cobranca "1" *-- "0..*" ItemCobranca : itens
```

### Regras de negócio no modelo

| Classe | Regra |
| --- | --- |
| `Curriculo.getSituacao` | Compara a data de hoje com o período: agendado, aberto, aguardando encerramento ou encerrado. |
| `Curriculo.isPeriodoAberto` | Matrícula e cancelamento só são aceitos com a situação `ABERTO`. |
| `OfertaDisciplina.isLotada` / `getVagas` | A disciplina aceita no máximo 60 alunos. |
| `OfertaDisciplina.encerrar` | No fim do período: 3 alunos ou mais → `ATIVA`; menos de 3 → `CANCELADA`. |
| `TipoMatricula.getLimite` | Limite por semestre: `OBRIGATORIA` = 4 (1ª opção) e `OPTATIVA` = 2. |
| `Cobranca.atualizar` | Troca os itens cobrados e recalcula o valor total. |

`OfertaDisciplina` guarda uma cópia do código, nome, créditos e valor da disciplina e do nome do professor,
para que as telas do aluno e do professor não precisem buscar esses dados em outras coleções. Quando a
secretaria edita uma disciplina ou um professor, `copiarDados` atualiza essas cópias.

Os dados ficam em sete coleções do MongoDB: `usuarios` (alunos, professores e secretaria, diferenciados
pelo campo `perfil`), `cursos`, `disciplinas`, `curriculos`, `ofertas`, `matriculas` e `cobrancas`.

## Serviços (`service`)

```mermaid
classDiagram
    direction LR

    class MatriculaService {
        +listarCurriculosAbertos() List~Curriculo~
        +listarOfertasAbertas() List~OfertaDisciplina~
        +listarMatriculasDoAluno(String alunoId) List~Matricula~
        +matricular(String alunoId, MatriculaRequest dados) Matricula
        +cancelar(String alunoId, String matriculaId) void
        +listarDisciplinasDoProfessor(String professorId) List~OfertaDisciplina~
        +listarAlunosDaDisciplina(String professorId, String ofertaId) List~Usuario~
        -atualizarTotalDeInscritos(OfertaDisciplina oferta) void
        -garantirPeriodoAberto(Curriculo curriculo) void
    }
    class CurriculoService {
        +listar() List~Curriculo~
        +criar(Curriculo dados) Curriculo
        +listarOfertas(String curriculoId) List~OfertaDisciplina~
        +adicionarOferta(String curriculoId, NovaOfertaRequest dados) OfertaDisciplina
        +removerOferta(String curriculoId, String ofertaId) void
        +encerrarPeriodo(String id) Curriculo
        -buscar(String id) Curriculo
        -definirPeriodo(Curriculo curriculo, Curriculo dados) void
        -garantirQueNaoFoiEncerrado(Curriculo curriculo) void
    }
    class CobrancaService {
        +notificar(String alunoId, Curriculo curriculo) void
    }
    class UsuarioService {
        +buscarPorLogin(String login) Usuario
        +listarAlunos() List~Usuario~
        +salvarAluno(String id, Aluno dados) Aluno
        +excluirAluno(String id) void
        +listarProfessores() List~Usuario~
        +salvarProfessor(String id, Professor dados) Professor
        +excluirProfessor(String id) void
    }
    class CursoService {
        +listar() List~Curso~
        +salvar(String id, Curso dados) Curso
        +excluir(String id) void
    }
    class DisciplinaService {
        +listar() List~Disciplina~
        +salvar(String id, Disciplina dados) Disciplina
        +excluir(String id) void
    }

    MatriculaService --> CobrancaService : notifica a cada matrícula e cancelamento
    CurriculoService --> CobrancaService : notifica no encerramento
```

`CobrancaService` simula o sistema de cobranças da universidade: a cada notificação ele refaz a lista de
disciplinas cobradas do aluno no semestre (sem as canceladas) e grava na coleção `cobrancas`.

Os métodos `salvar` recebem `id = null` para cadastrar e o id do registro para editar. Os métodos `excluir`
impedem exclusões que deixariam dados sem referência, como um curso com disciplinas ou um professor com
disciplinas ofertadas.
