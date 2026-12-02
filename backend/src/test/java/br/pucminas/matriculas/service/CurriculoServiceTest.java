package br.pucminas.matriculas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusOferta;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaDisciplinaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class CurriculoServiceTest {

    @Mock
    private CurriculoRepository curriculoRepository;
    @Mock
    private OfertaDisciplinaRepository ofertaRepository;
    @Mock
    private DisciplinaRepository disciplinaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private MatriculaRepository matriculaRepository;
    @Mock
    private CobrancaService cobrancaService;

    @InjectMocks
    private CurriculoService curriculoService;

    @Test
    void encerramentoAtivaDisciplinasComTresAlunosECancelaAsDemais() {
        Curriculo curriculo = curriculo(LocalDate.now().minusDays(10), LocalDate.now().minusDays(1));
        OfertaDisciplina comTresAlunos = oferta(curriculo, "oferta-1", "ES105");
        OfertaDisciplina comDoisAlunos = oferta(curriculo, "oferta-2", "ES106");
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));
        when(ofertaRepository.findByCurriculoIdOrderByCodigoAsc("curriculo-1"))
                .thenReturn(List.of(comTresAlunos, comDoisAlunos));
        when(matriculaRepository.countByOfertaId("oferta-1")).thenReturn(3L);
        when(matriculaRepository.countByOfertaId("oferta-2")).thenReturn(2L);
        when(matriculaRepository.findByCurriculoId("curriculo-1")).thenReturn(List.of(
                new Matricula("aluno-1", comTresAlunos, TipoMatricula.OBRIGATORIA),
                new Matricula("aluno-2", comDoisAlunos, TipoMatricula.OPTATIVA)));

        curriculoService.encerrarPeriodo("curriculo-1");

        assertEquals(StatusOferta.ATIVA, comTresAlunos.getStatus());
        assertEquals(StatusOferta.CANCELADA, comDoisAlunos.getStatus());
        assertTrue(curriculo.isEncerrado());
        verify(curriculoRepository).save(curriculo);
        verify(cobrancaService).notificar("aluno-1", curriculo);
        verify(cobrancaService).notificar("aluno-2", curriculo);
    }

    @Test
    void naoEncerraAntesDoPeriodoComecar() {
        Curriculo curriculo = curriculo(LocalDate.now().plusDays(3), LocalDate.now().plusDays(20));
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));

        assertThrows(RegraNegocioException.class, () -> curriculoService.encerrarPeriodo("curriculo-1"));
        verify(curriculoRepository, never()).save(any());
    }

    @Test
    void naoEncerraDuasVezes() {
        Curriculo curriculo = curriculo(LocalDate.now().minusDays(10), LocalDate.now().minusDays(1));
        curriculo.setEncerrado(true);
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));

        assertThrows(RegraNegocioException.class, () -> curriculoService.encerrarPeriodo("curriculo-1"));
        verify(curriculoRepository, never()).save(any());
    }

    @Test
    void naoRemoveDisciplinaQueJaTemAlunos() {
        Curriculo curriculo = curriculo(LocalDate.now().minusDays(1), LocalDate.now().plusDays(10));
        OfertaDisciplina oferta = oferta(curriculo, "oferta-1", "ES105");
        oferta.setTotalInscritos(1);
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));
        when(ofertaRepository.findById("oferta-1")).thenReturn(Optional.of(oferta));

        assertThrows(RegraNegocioException.class, () -> curriculoService.removerOferta("curriculo-1", "oferta-1"));
        verify(ofertaRepository, never()).delete(any());
    }

    private static Curriculo curriculo(LocalDate inicio, LocalDate fim) {
        Curriculo curriculo = new Curriculo();
        ReflectionTestUtils.setField(curriculo, "id", "curriculo-1");
        curriculo.setSemestre("2027/1");
        curriculo.setInicioMatriculas(inicio);
        curriculo.setFimMatriculas(fim);
        return curriculo;
    }

    private static OfertaDisciplina oferta(Curriculo curriculo, String id, String codigo) {
        Disciplina disciplina = new Disciplina();
        disciplina.setCodigo(codigo);
        disciplina.setNome("Disciplina " + codigo);
        disciplina.setCreditos(4);
        disciplina.setValor(new BigDecimal("520.00"));
        Professor professor = new Professor();
        professor.setNome("Ana Paula Souza");

        OfertaDisciplina oferta = new OfertaDisciplina(curriculo, disciplina, professor);
        ReflectionTestUtils.setField(oferta, "id", id);
        return oferta;
    }
}
