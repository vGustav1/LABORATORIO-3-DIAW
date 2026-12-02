package br.pucminas.matriculas.service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.NovaOfertaRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.SituacaoPeriodo;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaDisciplinaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

@Service
public class CurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final OfertaDisciplinaRepository ofertaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MatriculaRepository matriculaRepository;
    private final CobrancaService cobrancaService;

    public CurriculoService(CurriculoRepository curriculoRepository, OfertaDisciplinaRepository ofertaRepository,
            DisciplinaRepository disciplinaRepository, UsuarioRepository usuarioRepository,
            MatriculaRepository matriculaRepository, CobrancaService cobrancaService) {
        this.curriculoRepository = curriculoRepository;
        this.ofertaRepository = ofertaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.usuarioRepository = usuarioRepository;
        this.matriculaRepository = matriculaRepository;
        this.cobrancaService = cobrancaService;
    }

    public List<Curriculo> listar() {
        return curriculoRepository.findAllByOrderBySemestreDesc();
    }

    public Curriculo criar(Curriculo dados) {
        Optional<Curriculo> mesmoSemestre = curriculoRepository.findBySemestre(dados.getSemestre());
        if (mesmoSemestre.isPresent()) {
            throw new RegraNegocioException("Já existe um currículo para o semestre " + dados.getSemestre() + ".");
        }
        Curriculo curriculo = new Curriculo();
        curriculo.setSemestre(dados.getSemestre());
        definirPeriodo(curriculo, dados);
        return curriculoRepository.save(curriculo);
    }

    public List<OfertaDisciplina> listarOfertas(String curriculoId) {
        buscar(curriculoId);
        return ofertaRepository.findByCurriculoIdOrderByCodigoAsc(curriculoId);
    }

    public OfertaDisciplina adicionarOferta(String curriculoId, NovaOfertaRequest dados) {
        Curriculo curriculo = buscar(curriculoId);
        garantirQueNaoFoiEncerrado(curriculo);

        Disciplina disciplina = disciplinaRepository.findById(dados.disciplinaId())
                .orElseThrow(() -> new NaoEncontradoException("Disciplina não encontrada."));
        Professor professor = usuarioRepository.findById(dados.professorId())
                .filter(usuario -> usuario instanceof Professor)
                .map(usuario -> (Professor) usuario)
                .orElseThrow(() -> new NaoEncontradoException("Professor não encontrado."));
        if (ofertaRepository.existsByCurriculoIdAndDisciplinaId(curriculoId, disciplina.getId())) {
            throw new RegraNegocioException("A disciplina " + disciplina.getCodigo() + " já está neste currículo.");
        }
        return ofertaRepository.save(new OfertaDisciplina(curriculo, disciplina, professor));
    }

    public void removerOferta(String curriculoId, String ofertaId) {
        Curriculo curriculo = buscar(curriculoId);
        garantirQueNaoFoiEncerrado(curriculo);

        OfertaDisciplina oferta = ofertaRepository.findById(ofertaId)
                .filter(encontrada -> encontrada.getCurriculoId().equals(curriculoId))
                .orElseThrow(() -> new NaoEncontradoException("Disciplina ofertada não encontrada."));
        if (oferta.getTotalInscritos() > 0) {
            throw new RegraNegocioException("Não é possível remover: a disciplina já tem alunos matriculados.");
        }
        ofertaRepository.delete(oferta);
    }

    public Curriculo encerrarPeriodo(String id) {
        Curriculo curriculo = buscar(id);
        garantirQueNaoFoiEncerrado(curriculo);
        if (curriculo.getSituacao() == SituacaoPeriodo.AGENDADO) {
            throw new RegraNegocioException("O período de matrículas do semestre " + curriculo.getSemestre()
                    + " ainda não começou.");
        }

        List<OfertaDisciplina> ofertas = ofertaRepository.findByCurriculoIdOrderByCodigoAsc(id);
        for (OfertaDisciplina oferta : ofertas) {
            int inscritos = (int) matriculaRepository.countByOfertaId(oferta.getId());
            oferta.encerrar(inscritos);
        }
        ofertaRepository.saveAll(ofertas);

        curriculo.setEncerrado(true);
        curriculoRepository.save(curriculo);

        Set<String> alunos = new HashSet<>();
        for (Matricula matricula : matriculaRepository.findByCurriculoId(id)) {
            alunos.add(matricula.getAlunoId());
        }
        for (String alunoId : alunos) {
            cobrancaService.notificar(alunoId, curriculo);
        }
        return curriculo;
    }

    private Curriculo buscar(String id) {
        return curriculoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Currículo não encontrado."));
    }

    private void definirPeriodo(Curriculo curriculo, Curriculo dados) {
        if (dados.getFimMatriculas().isBefore(dados.getInicioMatriculas())) {
            throw new RegraNegocioException("A data de fim das matrículas deve ser igual ou posterior à data de início.");
        }
        curriculo.setInicioMatriculas(dados.getInicioMatriculas());
        curriculo.setFimMatriculas(dados.getFimMatriculas());
    }

    private void garantirQueNaoFoiEncerrado(Curriculo curriculo) {
        if (curriculo.isEncerrado()) {
            throw new RegraNegocioException("O período de matrículas do semestre " + curriculo.getSemestre()
                    + " já foi encerrado.");
        }
    }
}
