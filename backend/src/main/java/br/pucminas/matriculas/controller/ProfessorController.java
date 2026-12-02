package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final UsuarioService usuarioService;

    public ProfessorController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listarProfessores();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Professor criar(@Valid @RequestBody Professor professor) {
        return usuarioService.salvarProfessor(null, professor);
    }

    @PutMapping("/{id}")
    public Professor atualizar(@PathVariable String id, @Valid @RequestBody Professor professor) {
        return usuarioService.salvarProfessor(id, professor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        usuarioService.excluirProfessor(id);
    }
}
