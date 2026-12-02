package br.pucminas.matriculas.model;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Document("disciplinas")
public class Disciplina {

    @Id
    private String id;

    @NotBlank(message = "Informe o código da disciplina.")
    @Indexed(unique = true)
    private String codigo;

    @NotBlank(message = "Informe o nome da disciplina.")
    private String nome;

    @Positive(message = "O número de créditos deve ser maior que zero.")
    private int creditos;

    @NotNull(message = "Informe o valor da disciplina.")
    @PositiveOrZero(message = "O valor não pode ser negativo.")
    private BigDecimal valor;

    @NotBlank(message = "Selecione o curso.")
    private String cursoId;

    public String getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }
}
