package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.NovaOfertaRequest;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.service.CurriculoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/curriculos")
public class CurriculoController {

    private final CurriculoService curriculoService;

    public CurriculoController(CurriculoService curriculoService) {
        this.curriculoService = curriculoService;
    }

    @GetMapping
    public List<Curriculo> listar() {
        return curriculoService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Curriculo criar(@Valid @RequestBody Curriculo curriculo) {
        return curriculoService.criar(curriculo);
    }

    @GetMapping("/{id}/ofertas")
    public List<OfertaDisciplina> listarOfertas(@PathVariable String id) {
        return curriculoService.listarOfertas(id);
    }

    @PostMapping("/{id}/ofertas")
    @ResponseStatus(HttpStatus.CREATED)
    public OfertaDisciplina adicionarOferta(@PathVariable String id, @Valid @RequestBody NovaOfertaRequest dados) {
        return curriculoService.adicionarOferta(id, dados);
    }

    @DeleteMapping("/{id}/ofertas/{ofertaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerOferta(@PathVariable String id, @PathVariable String ofertaId) {
        curriculoService.removerOferta(id, ofertaId);
    }

    @PostMapping("/{id}/encerramento")
    public Curriculo encerrarPeriodo(@PathVariable String id) {
        return curriculoService.encerrarPeriodo(id);
    }
}
