package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Disciplina;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findAllByOrderByCodigoAsc();

    Optional<Disciplina> findByCodigo(String codigo);

    boolean existsByCursoId(String cursoId);
}
