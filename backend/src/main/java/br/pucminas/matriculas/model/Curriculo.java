package br.pucminas.matriculas.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Document("curriculos")
public class Curriculo {

    @Id
    private String id;

    @NotBlank(message = "Informe o semestre.")
    @Pattern(regexp = "\\d{4}/[12]", message = "Informe o semestre no formato AAAA/1 ou AAAA/2.")
    @Indexed(unique = true)
    private String semestre;

    @NotNull(message = "Informe a data de início das matrículas.")
    private LocalDate inicioMatriculas;

    @NotNull(message = "Informe a data de fim das matrículas.")
    private LocalDate fimMatriculas;

    private boolean encerrado;

    public SituacaoPeriodo getSituacao() {
        LocalDate hoje = LocalDate.now();
        if (encerrado) {
            return SituacaoPeriodo.ENCERRADO;
        }
        if (hoje.isBefore(inicioMatriculas)) {
            return SituacaoPeriodo.AGENDADO;
        }
        if (hoje.isAfter(fimMatriculas)) {
            return SituacaoPeriodo.AGUARDANDO_ENCERRAMENTO;
        }
        return SituacaoPeriodo.ABERTO;
    }

    public boolean isPeriodoAberto() {
        return getSituacao() == SituacaoPeriodo.ABERTO;
    }

    public String getId() {
        return id;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public LocalDate getInicioMatriculas() {
        return inicioMatriculas;
    }

    public void setInicioMatriculas(LocalDate inicioMatriculas) {
        this.inicioMatriculas = inicioMatriculas;
    }

    public LocalDate getFimMatriculas() {
        return fimMatriculas;
    }

    public void setFimMatriculas(LocalDate fimMatriculas) {
        this.fimMatriculas = fimMatriculas;
    }

    public boolean isEncerrado() {
        return encerrado;
    }

    public void setEncerrado(boolean encerrado) {
        this.encerrado = encerrado;
    }
}
