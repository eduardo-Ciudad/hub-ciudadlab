package br.com.ciudadlab.hub.modules.auth.application.port.in;

import java.util.UUID;

public record UsuarioRegistrado(UUID id, String nome, String email) {
}
