package br.pucminas.matriculas.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.ItemCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.model.StatusOferta;
import br.pucminas.matriculas.repository.CobrancaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaDisciplinaRepository;

@Service
public class CobrancaService {

    private final CobrancaRepository cobrancaRepository;
    private final MatriculaRepository matriculaRepository;
    private final OfertaDisciplinaRepository ofertaRepository;

    public CobrancaService(CobrancaRepository cobrancaRepository, MatriculaRepository matriculaRepository,
            OfertaDisciplinaRepository ofertaRepository) {
        this.cobrancaRepository = cobrancaRepository;
        this.matriculaRepository = matriculaRepository;
        this.ofertaRepository = ofertaRepository;
    }

    public void notificar(String alunoId, Curriculo curriculo) {
        List<ItemCobranca> itens = new ArrayList<>();
        for (Matricula matricula : matriculaRepository.findByAlunoIdAndCurriculoId(alunoId, curriculo.getId())) {
            OfertaDisciplina oferta = ofertaRepository.findById(matricula.getOfertaId()).orElse(null);
            if (oferta != null && oferta.getStatus() != StatusOferta.CANCELADA) {
                itens.add(new ItemCobranca(oferta.getCodigo(), oferta.getNome(), oferta.getValor()));
            }
        }

        Cobranca cobranca = cobrancaRepository.findByAlunoIdAndCurriculoId(alunoId, curriculo.getId())
                .orElseGet(() -> new Cobranca(alunoId, curriculo));
        cobranca.atualizar(itens);
        cobrancaRepository.save(cobranca);
    }
}
