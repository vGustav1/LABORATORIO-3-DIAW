package br.pucminas.matriculas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class CurriculoTest {

    private final LocalDate hoje = LocalDate.now();

    @Test
    void periodoAbertoEntreAsDatasInclusive() {
        assertTrue(curriculo(hoje, hoje).isPeriodoAberto());
        assertTrue(curriculo(hoje.minusDays(5), hoje.plusDays(5)).isPeriodoAberto());
    }

    @Test
    void periodoQueAindaNaoComecouEstaAgendado() {
        Curriculo curriculo = curriculo(hoje.plusDays(1), hoje.plusDays(10));

        assertEquals(SituacaoPeriodo.AGENDADO, curriculo.getSituacao());
        assertFalse(curriculo.isPeriodoAberto());
    }

    @Test
    void periodoQueJaTerminouAguardaEncerramento() {
        Curriculo curriculo = curriculo(hoje.minusDays(10), hoje.minusDays(1));

        assertEquals(SituacaoPeriodo.AGUARDANDO_ENCERRAMENTO, curriculo.getSituacao());
        assertFalse(curriculo.isPeriodoAberto());
    }

    @Test
    void depoisDeEncerradoNaoAbreMais() {
        Curriculo curriculo = curriculo(hoje.minusDays(5), hoje.plusDays(5));
        curriculo.setEncerrado(true);

        assertEquals(SituacaoPeriodo.ENCERRADO, curriculo.getSituacao());
        assertFalse(curriculo.isPeriodoAberto());
    }

    private static Curriculo curriculo(LocalDate inicio, LocalDate fim) {
        Curriculo curriculo = new Curriculo();
        curriculo.setSemestre("2027/1");
        curriculo.setInicioMatriculas(inicio);
        curriculo.setFimMatriculas(fim);
        return curriculo;
    }
}
