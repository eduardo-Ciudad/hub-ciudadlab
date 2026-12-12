package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import br.com.ciudadlab.hub.modules.auth.application.port.in.BuscarPerfilUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.PerfilUsuario;
import br.com.ciudadlab.hub.shared.security.UsuarioLogado;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final BuscarPerfilUseCase buscarPerfil;

    public UsuarioController(BuscarPerfilUseCase buscarPerfil) {
        this.buscarPerfil = buscarPerfil;
    }

    @GetMapping("/me")
    ResponseEntity<PerfilUsuario> me(@UsuarioLogado UUID usuarioId) {
        return ResponseEntity.ok(buscarPerfil.executar(usuarioId));
    }
}
