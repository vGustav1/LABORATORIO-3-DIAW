package br.pucminas.matriculas.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaDisciplinaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final OfertaDisciplinaRepository ofertaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, CursoRepository cursoRepository,
            MatriculaRepository matriculaRepository, OfertaDisciplinaRepository ofertaRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.matriculaRepository = matriculaRepository;
        this.ofertaRepository = ofertaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario buscarPorLogin(String login) {
        return usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
    }

    public List<Usuario> listarAlunos() {
        return usuarioRepository.findByPerfilOrderByNomeAsc(Perfil.ALUNO);
    }

    public Aluno salvarAluno(String id, Aluno dados) {
        Aluno aluno = id == null ? new Aluno() : (Aluno) buscar(id, Perfil.ALUNO);
        if (!cursoRepository.existsById(dados.getCursoId())) {
            throw new RegraNegocioException("Curso não encontrado.");
        }
        aluno.setCursoId(dados.getCursoId());
        preencherDadosDeAcesso(aluno, dados);
        return usuarioRepository.save(aluno);
    }

    public void excluirAluno(String id) {
        Usuario aluno = buscar(id, Perfil.ALUNO);
        if (matriculaRepository.existsByAlunoId(id)) {
            throw new RegraNegocioException("Não é possível excluir: o aluno tem matrículas.");
        }
        usuarioRepository.delete(aluno);
    }

    public List<Usuario> listarProfessores() {
        return usuarioRepository.findByPerfilOrderByNomeAsc(Perfil.PROFESSOR);
    }

    public Professor salvarProfessor(String id, Professor dados) {
        Professor professor = id == null ? new Professor() : (Professor) buscar(id, Perfil.PROFESSOR);
        preencherDadosDeAcesso(professor, dados);
        professor = usuarioRepository.save(professor);

        List<OfertaDisciplina> ofertas = ofertaRepository.findByProfessorIdOrderBySemestreDescCodigoAsc(professor.getId());
        for (OfertaDisciplina oferta : ofertas) {
            oferta.copiarDados(professor);
        }
        ofertaRepository.saveAll(ofertas);
        return professor;
    }

    public void excluirProfessor(String id) {
        Usuario professor = buscar(id, Perfil.PROFESSOR);
        if (ofertaRepository.existsByProfessorId(id)) {
            throw new RegraNegocioException("Não é possível excluir: o professor leciona disciplinas ofertadas.");
        }
        usuarioRepository.delete(professor);
    }

    private void preencherDadosDeAcesso(Usuario usuario, Usuario dados) {
        String login = dados.getLogin().trim();
        Optional<Usuario> mesmoLogin = usuarioRepository.findByLogin(login);
        if (mesmoLogin.isPresent() && !mesmoLogin.get().getId().equals(usuario.getId())) {
            throw new RegraNegocioException("O usuário \"" + login + "\" já está em uso.");
        }

        boolean senhaInformada = dados.getSenha() != null && !dados.getSenha().isBlank();
        if (usuario.getId() == null && !senhaInformada) {
            throw new RegraNegocioException("Informe a senha do novo usuário.");
        }

        usuario.setNome(dados.getNome().trim());
        usuario.setLogin(login);
        if (senhaInformada) {
            usuario.setSenha(passwordEncoder.encode(dados.getSenha()));
        }
    }

    private Usuario buscar(String id, Perfil perfil) {
        return usuarioRepository.findById(id)
                .filter(usuario -> usuario.getPerfil() == perfil)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
    }
}
