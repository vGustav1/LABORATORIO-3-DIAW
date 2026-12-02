package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Usuario;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {

    Optional<Usuario> findByLogin(String login);

    List<Usuario> findByPerfilOrderByNomeAsc(Perfil perfil);

    @Query(value = "{ 'perfil': 'ALUNO', 'cursoId': ?0 }", exists = true)
    boolean existeAlunoNoCurso(String cursoId);
}
