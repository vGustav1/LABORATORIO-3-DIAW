package br.pucminas.matriculas.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.OfertaDisciplinaRepository;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final CursoRepository cursoRepository;
    private final OfertaDisciplinaRepository ofertaRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository, CursoRepository cursoRepository,
            OfertaDisciplinaRepository ofertaRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.cursoRepository = cursoRepository;
        this.ofertaRepository = ofertaRepository;
    }

    public List<Disciplina> listar() {
        return disciplinaRepository.findAllByOrderByCodigoAsc();
    }

    public Disciplina salvar(String id, Disciplina dados) {
        Disciplina disciplina = id == null ? new Disciplina() : buscar(id);

        String codigo = dados.getCodigo().trim().toUpperCase();
        Optional<Disciplina> mesmoCodigo = disciplinaRepository.findByCodigo(codigo);
        if (mesmoCodigo.isPresent() && !mesmoCodigo.get().getId().equals(disciplina.getId())) {
            throw new RegraNegocioException("Já existe uma disciplina com o código " + codigo + ".");
        }
        if (!cursoRepository.existsById(dados.getCursoId())) {
            throw new RegraNegocioException("Curso não encontrado.");
        }

        disciplina.setCodigo(codigo);
        disciplina.setNome(dados.getNome().trim());
        disciplina.setCreditos(dados.getCreditos());
        disciplina.setValor(dados.getValor());
        disciplina.setCursoId(dados.getCursoId());
        disciplina = disciplinaRepository.save(disciplina);

        List<OfertaDisciplina> ofertas = ofertaRepository.findByDisciplinaId(disciplina.getId());
        for (OfertaDisciplina oferta : ofertas) {
            oferta.copiarDados(disciplina);
        }
        ofertaRepository.saveAll(ofertas);
        return disciplina;
    }

    public void excluir(String id) {
        Disciplina disciplina = buscar(id);
        if (ofertaRepository.existsByDisciplinaId(id)) {
            throw new RegraNegocioException("Não é possível excluir: a disciplina já foi ofertada em um currículo.");
        }
        disciplinaRepository.delete(disciplina);
    }

    private Disciplina buscar(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Disciplina não encontrada."));
    }
}
