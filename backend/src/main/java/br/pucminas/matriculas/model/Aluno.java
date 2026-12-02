package br.pucminas.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;

@Document("usuarios")
@TypeAlias("aluno")
public class Aluno extends Usuario {

    @NotBlank(message = "Selecione o curso.")
    private String cursoId;

    public Aluno() {
        super(Perfil.ALUNO);
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }
}
