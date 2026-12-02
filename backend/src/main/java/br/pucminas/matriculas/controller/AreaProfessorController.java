package br.pucminas.matriculas.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.model.OfertaDisciplina;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.UsuarioService;

@RestController
@RequestMapping("/api/professor")
public class AreaProfessorController {

    private final MatriculaService matriculaService;
    private final UsuarioService usuarioService;

    public AreaProfessorController(MatriculaService matriculaService, UsuarioService usuarioService) {
        this.matriculaService = matriculaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/disciplinas")
    public List<OfertaDisciplina> minhasDisciplinas(Principal usuarioLogado) {
        return matriculaService.listarDisciplinasDoProfessor(professorId(usuarioLogado));
    }

    @GetMapping("/disciplinas/{ofertaId}/alunos")
    public List<Usuario> alunosMatriculados(Principal usuarioLogado, @PathVariable String ofertaId) {
        return matriculaService.listarAlunosDaDisciplina(professorId(usuarioLogado), ofertaId);
    }

    private String professorId(Principal usuarioLogado) {
        return usuarioService.buscarPorLogin(usuarioLogado.getName()).getId();
    }
}
