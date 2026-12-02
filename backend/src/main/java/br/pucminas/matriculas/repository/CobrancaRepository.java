package br.pucminas.matriculas.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Cobranca;

public interface CobrancaRepository extends MongoRepository<Cobranca, String> {

    Optional<Cobranca> findByAlunoIdAndCurriculoId(String alunoId, String curriculoId);
}
