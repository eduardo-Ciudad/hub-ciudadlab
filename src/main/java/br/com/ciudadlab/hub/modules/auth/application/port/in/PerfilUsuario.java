package br.com.ciudadlab.hub.modules.auth.application.port.in;

import java.util.UUID;

public record PerfilUsuario(UUID id, String nome, String email) {
}
