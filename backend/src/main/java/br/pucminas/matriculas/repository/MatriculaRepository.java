package br.pucminas.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.TipoMatricula;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoId(String alunoId);

    List<Matricula> findByAlunoIdAndCurriculoId(String alunoId, String curriculoId);

    List<Matricula> findByOfertaId(String ofertaId);

    List<Matricula> findByCurriculoId(String curriculoId);

    long countByOfertaId(String ofertaId);

    long countByAlunoIdAndCurriculoIdAndTipo(String alunoId, String curriculoId, TipoMatricula tipo);

    boolean existsByAlunoIdAndOfertaId(String alunoId, String ofertaId);

    boolean existsByAlunoId(String alunoId);
}
