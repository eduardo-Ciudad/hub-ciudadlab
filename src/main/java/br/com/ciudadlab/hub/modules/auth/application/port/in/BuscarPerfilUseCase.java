package br.com.ciudadlab.hub.modules.auth.application.port.in;

import java.util.UUID;

public interface BuscarPerfilUseCase {

    PerfilUsuario executar(UUID usuarioId);
}
