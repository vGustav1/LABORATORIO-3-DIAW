package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.TipoMatricula;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MatriculaRequest(
        @NotBlank(message = "Escolha a disciplina.") String ofertaId,
        @NotNull(message = "Escolha o tipo da matrícula.") TipoMatricula tipo) {
}
