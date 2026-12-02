package br.pucminas.matriculas.model;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("ofertas")
public class OfertaDisciplina {

    public static final int MAXIMO_ALUNOS = 60;

    public static final int MINIMO_ALUNOS = 3;

    @Id
    private String id;

    private String curriculoId;
    private String semestre;

    private String disciplinaId;
    private String codigo;
    private String nome;
    private int creditos;
    private BigDecimal valor;

    private String professorId;
    private String professorNome;

    private int totalInscritos;

    private StatusOferta status = StatusOferta.ABERTA;

    public OfertaDisciplina() {
    }

    public OfertaDisciplina(Curriculo curriculo, Disciplina disciplina, Professor professor) {
        this.curriculoId = curriculo.getId();
        this.semestre = curriculo.getSemestre();
        this.disciplinaId = disciplina.getId();
        copiarDados(disciplina);
        copiarDados(professor);
    }

    public void copiarDados(Disciplina disciplina) {
        this.codigo = disciplina.getCodigo();
        this.nome = disciplina.getNome();
        this.creditos = disciplina.getCreditos();
        this.valor = disciplina.getValor();
    }

    public void copiarDados(Professor professor) {
        this.professorId = professor.getId();
        this.professorNome = professor.getNome();
    }

    public boolean isLotada() {
        return totalInscritos >= MAXIMO_ALUNOS;
    }

    public int getVagas() {
        return Math.max(0, MAXIMO_ALUNOS - totalInscritos);
    }

    public void encerrar(int inscritos) {
        this.totalInscritos = inscritos;
        this.status = inscritos >= MINIMO_ALUNOS ? StatusOferta.ATIVA : StatusOferta.CANCELADA;
    }

    public String getId() {
        return id;
    }

    public String getCurriculoId() {
        return curriculoId;
    }

    public String getSemestre() {
        return semestre;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public int getCreditos() {
        return creditos;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getProfessorId() {
        return professorId;
    }

    public String getProfessorNome() {
        return professorNome;
    }

    public int getTotalInscritos() {
        return totalInscritos;
    }

    public void setTotalInscritos(int totalInscritos) {
        this.totalInscritos = totalInscritos;
    }

    public StatusOferta getStatus() {
        return status;
    }
}
