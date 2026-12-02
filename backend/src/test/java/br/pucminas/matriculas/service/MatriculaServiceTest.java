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
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaDisciplinaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class MatriculaServiceTest {

    private static final String ALUNO = "aluno-1";

    @Mock
    private MatriculaRepository matriculaRepository;
    @Mock
    private OfertaDisciplinaRepository ofertaRepository;
    @Mock
    private CurriculoRepository curriculoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private CobrancaService cobrancaService;

    @InjectMocks
    private MatriculaService matriculaService;

    private Curriculo curriculo;
    private OfertaDisciplina oferta;

    @BeforeEach
    void preparar() {
        curriculo = curriculo(LocalDate.now().minusDays(1), LocalDate.now().plusDays(10));
        oferta = oferta(curriculo);
    }

    @Test
    void matriculaDentroDoPeriodoSalvaAtualizaInscritosENotificaCobrancas() {
        prepararOfertaECurriculo();
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipo(ALUNO, "curriculo-1", TipoMatricula.OBRIGATORIA))
                .thenReturn(3L);
        when(matriculaRepository.countByOfertaId("oferta-1")).thenReturn(10L, 11L);
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Matricula matricula = matriculaService.matricular(ALUNO, new MatriculaRequest("oferta-1", TipoMatricula.OBRIGATORIA));

        assertEquals(ALUNO, matricula.getAlunoId());
        assertEquals("curriculo-1", matricula.getCurriculoId());
        assertEquals(11, oferta.getTotalInscritos());
        verify(ofertaRepository).save(oferta);
        verify(cobrancaService).notificar(ALUNO, curriculo);
    }

    @Test
    void naoMatriculaForaDoPeriodo() {
        curriculo = curriculo(LocalDate.now().plusDays(5), LocalDate.now().plusDays(20));
        oferta = oferta(curriculo);
        prepararOfertaECurriculo();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular(ALUNO, new MatriculaRequest("oferta-1", TipoMatricula.OBRIGATORIA)));

        assertTrue(erro.getMessage().contains("não está aberto"));
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void naoMatriculaDuasVezesNaMesmaDisciplina() {
        prepararOfertaECurriculo();
        when(matriculaRepository.existsByAlunoIdAndOfertaId(ALUNO, "oferta-1")).thenReturn(true);

        assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular(ALUNO, new MatriculaRequest("oferta-1", TipoMatricula.OPTATIVA)));
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void naoPermiteMaisDeQuatroObrigatorias() {
        prepararOfertaECurriculo();
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipo(ALUNO, "curriculo-1", TipoMatricula.OBRIGATORIA))
                .thenReturn(4L);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular(ALUNO, new MatriculaRequest("oferta-1", TipoMatricula.OBRIGATORIA)));

        assertTrue(erro.getMessage().contains("4 disciplinas obrigatórias"));
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void naoPermiteMaisDeDuasOptativas() {
        prepararOfertaECurriculo();
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipo(ALUNO, "curriculo-1", TipoMatricula.OPTATIVA))
                .thenReturn(2L);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular(ALUNO, new MatriculaRequest("oferta-1", TipoMatricula.OPTATIVA)));

        assertTrue(erro.getMessage().contains("2 disciplinas optativas"));
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void encerraAsInscricoesComSessentaAlunos() {
        prepararOfertaECurriculo();
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipo(ALUNO, "curriculo-1", TipoMatricula.OBRIGATORIA))
                .thenReturn(0L);
        when(matriculaRepository.countByOfertaId("oferta-1")).thenReturn(60L);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricular(ALUNO, new MatriculaRequest("oferta-1", TipoMatricula.OBRIGATORIA)));

        assertTrue(erro.getMessage().contains("60 alunos"));
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void cancelamentoApagaAMatriculaENotificaCobrancas() {
        Matricula matricula = matricula(ALUNO);
        when(matriculaRepository.findById("matricula-1")).thenReturn(Optional.of(matricula));
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));
        when(ofertaRepository.findById("oferta-1")).thenReturn(Optional.of(oferta));
        when(matriculaRepository.countByOfertaId("oferta-1")).thenReturn(0L);

        matriculaService.cancelar(ALUNO, "matricula-1");

        verify(matriculaRepository).delete(matricula);
        assertEquals(0, oferta.getTotalInscritos());
        verify(cobrancaService).notificar(ALUNO, curriculo);
    }

    @Test
    void naoCancelaDepoisDoEncerramento() {
        curriculo.setEncerrado(true);
        when(matriculaRepository.findById("matricula-1")).thenReturn(Optional.of(matricula(ALUNO)));
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));

        assertThrows(RegraNegocioException.class, () -> matriculaService.cancelar(ALUNO, "matricula-1"));
        verify(matriculaRepository, never()).delete(any());
    }

    @Test
    void alunoNaoCancelaMatriculaDeOutroAluno() {
        when(matriculaRepository.findById("matricula-1")).thenReturn(Optional.of(matricula("outro-aluno")));

        assertThrows(NaoEncontradoException.class, () -> matriculaService.cancelar(ALUNO, "matricula-1"));
        verify(matriculaRepository, never()).delete(any());
    }

    private void prepararOfertaECurriculo() {
        when(ofertaRepository.findById("oferta-1")).thenReturn(Optional.of(oferta));
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));
    }

    private static Curriculo curriculo(LocalDate inicio, LocalDate fim) {
        Curriculo curriculo = new Curriculo();
        ReflectionTestUtils.setField(curriculo, "id", "curriculo-1");
        curriculo.setSemestre("2027/1");
        curriculo.setInicioMatriculas(inicio);
        curriculo.setFimMatriculas(fim);
        return curriculo;
    }

    private static OfertaDisciplina oferta(Curriculo curriculo) {
        Disciplina disciplina = new Disciplina();
        ReflectionTestUtils.setField(disciplina, "id", "disciplina-1");
        disciplina.setCodigo("ES105");
        disciplina.setNome("Desenvolvimento e Integração de Aplicações Web");
        disciplina.setCreditos(4);
        disciplina.setValor(new BigDecimal("520.00"));

        Professor professor = new Professor();
        ReflectionTestUtils.setField(professor, "id", "professor-1");
        professor.setNome("Ana Paula Souza");

        OfertaDisciplina oferta = new OfertaDisciplina(curriculo, disciplina, professor);
        ReflectionTestUtils.setField(oferta, "id", "oferta-1");
        return oferta;
    }

    private Matricula matricula(String alunoId) {
        Matricula matricula = new Matricula(alunoId, oferta, TipoMatricula.OBRIGATORIA);
        ReflectionTestUtils.setField(matricula, "id", "matricula-1");
        return matricula;
    }
}
