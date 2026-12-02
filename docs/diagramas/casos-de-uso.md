# Diagrama de casos de uso

Atores primários: **Aluno**, **Professor** e **Secretaria**. Ator secundário: **Sistema de Cobranças**,
que recebe uma notificação sempre que as disciplinas cobradas de um aluno mudam.

Todos os casos de uso exigem que o usuário esteja autenticado (UC01).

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

## Descrição resumida

| Caso de uso | Ator | Regras do enunciado atendidas |
| --- | --- | --- |
| UC01 Fazer login | Todos | Todo usuário possui usuário e senha; cada perfil só acessa as próprias telas e endpoints. |
| UC02 Manter cursos | Secretaria | Curso tem nome e número de créditos. |
| UC03 Manter disciplinas | Secretaria | Disciplina pertence a um curso e tem créditos e valor. |
| UC04 Manter professores | Secretaria | Secretaria mantém informações dos professores. |
| UC05 Manter alunos | Secretaria | Secretaria mantém informações dos alunos. |
| UC06 Gerar currículo do semestre | Secretaria | A secretaria gera o currículo de cada semestre e define o período de matrículas. |
| UC07 Ofertar disciplina no currículo | Secretaria | Cada disciplina ofertada tem um professor e no máximo 60 alunos. |
| UC08 Encerrar período de matrículas | Secretaria | Disciplina com 3 ou mais alunos fica ativa; com menos, é cancelada. |
| UC09 Consultar disciplinas ofertadas | Aluno | Mostra vagas restantes e se as inscrições estão abertas. |
| UC10 Matricular-se em disciplina | Aluno | Até 4 obrigatórias + 2 optativas; somente no período; limite de 60 alunos. |
| UC11 Cancelar matrícula | Aluno | Somente durante o período de matrículas. |
| UC12 Consultar minhas matrículas | Aluno | Mostra as disciplinas escolhidas e o valor total enviado ao sistema de cobranças. |
| UC13 Consultar alunos matriculados | Professor | Professor vê os alunos de cada disciplina que leciona. |
| UC14 Notificar sistema de cobranças | Sistema de Cobranças | Após matrícula, cancelamento ou encerramento, o aluno é cobrado pelas disciplinas que vai cursar. |
