package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import br.com.ciudadlab.hub.modules.auth.application.port.in.AutenticarComando;
import br.com.ciudadlab.hub.modules.auth.application.port.in.AutenticarUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.LogoutUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RegistrarUsuarioComando;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RegistrarUsuarioUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RenovarTokenUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RegistrarUsuarioUseCase registrarUsuario;
    private final AutenticarUseCase autenticar;
    private final RenovarTokenUseCase renovarToken;
    private final LogoutUseCase logout;

    public AuthController(RegistrarUsuarioUseCase registrarUsuario,
                          AutenticarUseCase autenticar,
                          RenovarTokenUseCase renovarToken,
                          LogoutUseCase logout) {
        this.registrarUsuario = registrarUsuario;
        this.autenticar = autenticar;
        this.renovarToken = renovarToken;
        this.logout = logout;
    }

    @PostMapping("/registrar")
    ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistrarRequest request) {
        var comando = new RegistrarUsuarioComando(request.nome(), request.email(), request.senha());
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.de(registrarUsuario.executar(comando)));
    }

    @PostMapping("/login")
    ResponseEntity<TokensResponse> login(@Valid @RequestBody LoginRequest request) {
        var comando = new AutenticarComando(request.email(), request.senha());
        return ResponseEntity.ok(TokensResponse.de(autenticar.executar(comando)));
    }

    @PostMapping("/refresh")
    ResponseEntity<TokensResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(TokensResponse.de(renovarToken.executar(request.refreshToken())));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@RequestBody RefreshTokenRequest request) {
        logout.executar(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
