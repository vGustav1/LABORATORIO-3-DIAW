package br.pucminas.matriculas.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("cobrancas")
public class Cobranca {

    @Id
    private String id;

    private String alunoId;
    private String curriculoId;
    private String semestre;
    private List<ItemCobranca> itens = new ArrayList<>();
    private BigDecimal valorTotal = BigDecimal.ZERO;
    private LocalDateTime atualizadaEm;

    public Cobranca() {
    }

    public Cobranca(String alunoId, Curriculo curriculo) {
        this.alunoId = alunoId;
        this.curriculoId = curriculo.getId();
        this.semestre = curriculo.getSemestre();
    }

    public void atualizar(List<ItemCobranca> novosItens) {
        this.itens = novosItens;
        this.valorTotal = BigDecimal.ZERO;
        for (ItemCobranca item : novosItens) {
            this.valorTotal = this.valorTotal.add(item.valor());
        }
        this.atualizadaEm = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public String getCurriculoId() {
        return curriculoId;
    }

    public String getSemestre() {
        return semestre;
    }

    public List<ItemCobranca> getItens() {
        return itens;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public LocalDateTime getAtualizadaEm() {
        return atualizadaEm;
    }
}
