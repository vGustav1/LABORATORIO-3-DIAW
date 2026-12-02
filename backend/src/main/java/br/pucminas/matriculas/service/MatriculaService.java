package br.pucminas.matriculas.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaDisciplinaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final OfertaDisciplinaRepository ofertaRepository;
    private final CurriculoRepository curriculoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CobrancaService cobrancaService;

    public MatriculaService(MatriculaRepository matriculaRepository, OfertaDisciplinaRepository ofertaRepository,
            CurriculoRepository curriculoRepository, UsuarioRepository usuarioRepository,
            CobrancaService cobrancaService) {
        this.matriculaRepository = matriculaRepository;
        this.ofertaRepository = ofertaRepository;
        this.curriculoRepository = curriculoRepository;
        this.usuarioRepository = usuarioRepository;
        this.cobrancaService = cobrancaService;
    }

    public List<Curriculo> listarCurriculosAbertos() {
        List<Curriculo> abertos = new ArrayList<>();
        for (Curriculo curriculo : curriculoRepository.findByEncerradoFalseOrderBySemestreAsc()) {
            if (curriculo.isPeriodoAberto()) {
                abertos.add(curriculo);
            }
        }
        return abertos;
    }

    public List<OfertaDisciplina> listarOfertasAbertas() {
        List<OfertaDisciplina> ofertas = new ArrayList<>();
        for (Curriculo curriculo : listarCurriculosAbertos()) {
            ofertas.addAll(ofertaRepository.findByCurriculoIdOrderByCodigoAsc(curriculo.getId()));
        }
        return ofertas;
    }

    public List<Matricula> listarMatriculasDoAluno(String alunoId) {
        return matriculaRepository.findByAlunoId(alunoId);
    }

    public Matricula matricular(String alunoId, MatriculaRequest dados) {
        OfertaDisciplina oferta = ofertaRepository.findById(dados.ofertaId())
                .orElseThrow(() -> new NaoEncontradoException("Disciplina não encontrada."));
        Curriculo curriculo = buscarCurriculo(oferta.getCurriculoId());
        garantirPeriodoAberto(curriculo);

        if (matriculaRepository.existsByAlunoIdAndOfertaId(alunoId, oferta.getId())) {
            throw new RegraNegocioException("Você já está matriculado em " + oferta.getCodigo() + ".");
        }

        TipoMatricula tipo = dados.tipo();
        long jaEscolhidas = matriculaRepository.countByAlunoIdAndCurriculoIdAndTipo(alunoId, curriculo.getId(), tipo);
        if (jaEscolhidas >= tipo.getLimite()) {
            String nomeDoTipo = tipo == TipoMatricula.OBRIGATORIA ? "obrigatórias (1ª opção)" : "optativas";
            throw new RegraNegocioException("Você já escolheu " + tipo.getLimite() + " disciplinas " + nomeDoTipo
                    + " neste semestre, que é o limite.");
        }

        long inscritos = matriculaRepository.countByOfertaId(oferta.getId());
        if (inscritos >= OfertaDisciplina.MAXIMO_ALUNOS) {
            throw new RegraNegocioException("As inscrições de " + oferta.getCodigo() + " foram encerradas: a disciplina já tem "
                    + OfertaDisciplina.MAXIMO_ALUNOS + " alunos.");
        }

        Matricula matricula = matriculaRepository.save(new Matricula(alunoId, oferta, tipo));
        atualizarTotalDeInscritos(oferta);
        cobrancaService.notificar(alunoId, curriculo);
        return matricula;
    }

    public void cancelar(String alunoId, String matriculaId) {
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .filter(encontrada -> encontrada.getAlunoId().equals(alunoId))
                .orElseThrow(() -> new NaoEncontradoException("Matrícula não encontrada."));
        Curriculo curriculo = buscarCurriculo(matricula.getCurriculoId());
        garantirPeriodoAberto(curriculo);

        matriculaRepository.delete(matricula);
        ofertaRepository.findById(matricula.getOfertaId()).ifPresent(this::atualizarTotalDeInscritos);
        cobrancaService.notificar(alunoId, curriculo);
    }

    public List<OfertaDisciplina> listarDisciplinasDoProfessor(String professorId) {
        return ofertaRepository.findByProfessorIdOrderBySemestreDescCodigoAsc(professorId);
    }

    public List<Usuario> listarAlunosDaDisciplina(String professorId, String ofertaId) {
        OfertaDisciplina oferta = ofertaRepository.findById(ofertaId)
                .filter(encontrada -> encontrada.getProfessorId().equals(professorId))
                .orElseThrow(() -> new NaoEncontradoException("Disciplina não encontrada."));

        List<String> idsDosAlunos = new ArrayList<>();
        for (Matricula matricula : matriculaRepository.findByOfertaId(oferta.getId())) {
            idsDosAlunos.add(matricula.getAlunoId());
        }
        List<Usuario> alunos = new ArrayList<>(usuarioRepository.findAllById(idsDosAlunos));
        alunos.sort(Comparator.comparing(Usuario::getNome));
        return alunos;
    }

    private void atualizarTotalDeInscritos(OfertaDisciplina oferta) {
        oferta.setTotalInscritos((int) matriculaRepository.countByOfertaId(oferta.getId()));
        ofertaRepository.save(oferta);
    }

    private Curriculo buscarCurriculo(String id) {
        return curriculoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Currículo não encontrado."));
    }

    private void garantirPeriodoAberto(Curriculo curriculo) {
        if (!curriculo.isPeriodoAberto()) {
            throw new RegraNegocioException("O período de matrículas do semestre " + curriculo.getSemestre()
                    + " não está aberto.");
        }
    }
}
