package br.pucminas.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.OfertaDisciplina;

public interface OfertaDisciplinaRepository extends MongoRepository<OfertaDisciplina, String> {

    List<OfertaDisciplina> findByCurriculoIdOrderByCodigoAsc(String curriculoId);

    List<OfertaDisciplina> findByProfessorIdOrderBySemestreDescCodigoAsc(String professorId);

    List<OfertaDisciplina> findByDisciplinaId(String disciplinaId);

    boolean existsByCurriculoIdAndDisciplinaId(String curriculoId, String disciplinaId);

    boolean existsByDisciplinaId(String disciplinaId);

    boolean existsByProfessorId(String professorId);
}
