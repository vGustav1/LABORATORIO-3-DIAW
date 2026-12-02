package br.pucminas.matriculas.controller;

import java.security.Principal;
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

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aluno")
public class AreaAlunoController {

    private final MatriculaService matriculaService;
    private final UsuarioService usuarioService;

    public AreaAlunoController(MatriculaService matriculaService, UsuarioService usuarioService) {
        this.matriculaService = matriculaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/curriculos")
    public List<Curriculo> curriculosAbertos() {
        return matriculaService.listarCurriculosAbertos();
    }

    @GetMapping("/ofertas")
    public List<OfertaDisciplina> ofertas() {
        return matriculaService.listarOfertasAbertas();
    }

    @GetMapping("/matriculas")
    public List<Matricula> minhasMatriculas(Principal usuarioLogado) {
        return matriculaService.listarMatriculasDoAluno(alunoId(usuarioLogado));
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public Matricula matricular(Principal usuarioLogado, @Valid @RequestBody MatriculaRequest dados) {
        return matriculaService.matricular(alunoId(usuarioLogado), dados);
    }

    @DeleteMapping("/matriculas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(Principal usuarioLogado, @PathVariable String id) {
        matriculaService.cancelar(alunoId(usuarioLogado), id);
    }

    private String alunoId(Principal usuarioLogado) {
        return usuarioService.buscarPorLogin(usuarioLogado.getName()).getId();
    }
}
