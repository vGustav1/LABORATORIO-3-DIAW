package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioRepository usuarioRepository;

    public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository,
            UsuarioRepository usuarioRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Curso> listar() {
        return cursoRepository.findAllByOrderByNomeAsc();
    }

    public Curso salvar(String id, Curso dados) {
        Curso curso = id == null ? new Curso() : buscar(id);
        curso.setNome(dados.getNome().trim());
        curso.setCreditos(dados.getCreditos());
        return cursoRepository.save(curso);
    }

    public void excluir(String id) {
        Curso curso = buscar(id);
        if (disciplinaRepository.existsByCursoId(id)) {
            throw new RegraNegocioException("Não é possível excluir: o curso tem disciplinas cadastradas.");
        }
        if (usuarioRepository.existeAlunoNoCurso(id)) {
            throw new RegraNegocioException("Não é possível excluir: o curso tem alunos cadastrados.");
        }
        cursoRepository.delete(curso);
    }

    private Curso buscar(String id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Curso não encontrado."));
    }
}
