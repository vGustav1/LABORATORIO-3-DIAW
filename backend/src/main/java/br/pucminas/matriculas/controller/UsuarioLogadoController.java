package br.pucminas.matriculas.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.service.UsuarioService;

@RestController
public class UsuarioLogadoController {

    private final UsuarioService usuarioService;

    public UsuarioLogadoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/api/usuario-logado")
    public Usuario usuarioLogado(Principal usuarioLogado) {
        return usuarioService.buscarPorLogin(usuarioLogado.getName());
    }
}
