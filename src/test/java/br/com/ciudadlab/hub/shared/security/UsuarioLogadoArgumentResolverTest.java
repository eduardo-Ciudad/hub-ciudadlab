package br.com.ciudadlab.hub.shared.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioLogadoArgumentResolverTest {

    private final UsuarioLogadoArgumentResolver resolver = new UsuarioLogadoArgumentResolver();

    @SuppressWarnings("unused")
    void metodoDeExemplo(@UsuarioLogado UUID anotado, UUID semAnotacao, @UsuarioLogado String tipoErrado) {
    }

    private MethodParameter parametro(int indice) throws NoSuchMethodException {
        Method metodo = getClass().getDeclaredMethod("metodoDeExemplo", UUID.class, UUID.class, String.class);
        return new MethodParameter(metodo, indice);
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveSuportarSomenteUuidAnotado() throws Exception {
        assertThat(resolver.supportsParameter(parametro(0))).isTrue();
        assertThat(resolver.supportsParameter(parametro(1))).isFalse();
        assertThat(resolver.supportsParameter(parametro(2))).isFalse();
    }

    @Test
    void deveRetornarOIdDoSubjectDoJwt() throws Exception {
        UUID usuarioId = UUID.randomUUID();
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").subject(usuarioId.toString()).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

        assertThat(resolver.resolveArgument(parametro(0), null, null, null)).isEqualTo(usuarioId);
    }

    @Test
    void deveFalharSemAutenticacao() {
        assertThatThrownBy(() -> resolver.resolveArgument(parametro(0), null, null, null))
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }

    @Test
    void deveFalharComAutenticacaoQueNaoSejaJwt() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("eduardo", null, java.util.List.of()));

        assertThatThrownBy(() -> resolver.resolveArgument(parametro(0), null, null, null))
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }
}
