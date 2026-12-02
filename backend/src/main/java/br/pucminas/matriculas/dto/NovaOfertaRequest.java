package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record NovaOfertaRequest(
        @NotBlank(message = "Escolha a disciplina.") String disciplinaId,
        @NotBlank(message = "Escolha o professor.") String professorId) {
}
