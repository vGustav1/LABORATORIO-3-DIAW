package br.pucminas.matriculas.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("matriculas")
@CompoundIndex(name = "aluno_oferta", def = "{'alunoId': 1, 'ofertaId': 1}", unique = true)
public class Matricula {

    @Id
    private String id;

    private String alunoId;
    private String ofertaId;
    private String curriculoId;
    private TipoMatricula tipo;
    private LocalDate data;

    public Matricula() {
    }

    public Matricula(String alunoId, OfertaDisciplina oferta, TipoMatricula tipo) {
        this.alunoId = alunoId;
        this.ofertaId = oferta.getId();
        this.curriculoId = oferta.getCurriculoId();
        this.tipo = tipo;
        this.data = LocalDate.now();
    }

    public String getId() {
        return id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public String getOfertaId() {
        return ofertaId;
    }

    public String getCurriculoId() {
        return curriculoId;
    }

    public TipoMatricula getTipo() {
        return tipo;
    }

    public LocalDate getData() {
        return data;
    }
}
