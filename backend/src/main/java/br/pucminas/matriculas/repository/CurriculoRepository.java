package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Curriculo;

public interface CurriculoRepository extends MongoRepository<Curriculo, String> {

    List<Curriculo> findAllByOrderBySemestreDesc();

    List<Curriculo> findByEncerradoFalseOrderBySemestreAsc();

    Optional<Curriculo> findBySemestre(String semestre);
}
