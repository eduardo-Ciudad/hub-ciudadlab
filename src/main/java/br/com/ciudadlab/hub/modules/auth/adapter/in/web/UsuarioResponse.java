package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import br.com.ciudadlab.hub.modules.auth.application.port.in.UsuarioRegistrado;

import java.util.UUID;

public record UsuarioResponse(UUID id, String nome, String email) {

    static UsuarioResponse de(UsuarioRegistrado usuario) {
        return new UsuarioResponse(usuario.id(), usuario.nome(), usuario.email());
    }
}
