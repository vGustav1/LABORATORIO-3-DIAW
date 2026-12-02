package br.pucminas.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("usuarios")
@TypeAlias("professor")
public class Professor extends Usuario {

    public Professor() {
        super(Perfil.PROFESSOR);
    }
}
