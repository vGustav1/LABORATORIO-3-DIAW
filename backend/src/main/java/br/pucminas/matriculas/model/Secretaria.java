package br.pucminas.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("usuarios")
@TypeAlias("secretaria")
public class Secretaria extends Usuario {

    public Secretaria() {
        super(Perfil.SECRETARIA);
    }
}
