package br.pucminas.matriculas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OfertaDisciplinaTest {

    @Test
    void ficaAtivaComTresAlunosOuMais() {
        OfertaDisciplina oferta = new OfertaDisciplina();
        oferta.encerrar(3);

        assertEquals(StatusOferta.ATIVA, oferta.getStatus());
    }

    @Test
    void ficaCanceladaComMenosDeTresAlunos() {
        OfertaDisciplina oferta = new OfertaDisciplina();
        oferta.encerrar(2);

        assertEquals(StatusOferta.CANCELADA, oferta.getStatus());
    }

    @Test
    void ficaLotadaComSessentaAlunos() {
        OfertaDisciplina oferta = new OfertaDisciplina();

        oferta.setTotalInscritos(59);
        assertFalse(oferta.isLotada());
        assertEquals(1, oferta.getVagas());

        oferta.setTotalInscritos(60);
        assertTrue(oferta.isLotada());
        assertEquals(0, oferta.getVagas());
    }
}
