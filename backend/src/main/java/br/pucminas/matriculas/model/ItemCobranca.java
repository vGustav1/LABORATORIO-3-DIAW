package br.pucminas.matriculas.model;

import java.math.BigDecimal;

public record ItemCobranca(String codigo, String nome, BigDecimal valor) {
}
