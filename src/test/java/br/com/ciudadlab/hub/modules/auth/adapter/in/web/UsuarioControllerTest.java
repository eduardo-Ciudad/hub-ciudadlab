package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import br.com.ciudadlab.hub.modules.auth.application.exception.UsuarioNaoEncontradoException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.BuscarPerfilUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.PerfilUsuario;
import br.com.ciudadlab.hub.shared.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
@Import(SecurityConfig.class)
class UsuarioControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BuscarPerfilUseCase buscarPerfil;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void deveRetornarOPerfilDoUsuarioDoToken() throws Exception {
        when(buscarPerfil.executar(USUARIO_ID)).thenReturn(new PerfilUsuario(USUARIO_ID, "Eduardo", "eduardo@email.com"));

        mockMvc.perform(get("/usuarios/me").with(jwt().jwt(token -> token.subject(USUARIO_ID.toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(USUARIO_ID.toString()))
                .andExpect(jsonPath("$.nome").value("Eduardo"))
                .andExpect(jsonPath("$.email").value("eduardo@email.com"));
    }

    @Test
    void usuarioExcluidoComTokenValidoDeveRetornar404() throws Exception {
        when(buscarPerfil.executar(USUARIO_ID)).thenThrow(new UsuarioNaoEncontradoException());

        mockMvc.perform(get("/usuarios/me").with(jwt().jwt(token -> token.subject(USUARIO_ID.toString()))))
                .andExpect(status().isNotFound());
    }

    @Test
    void semTokenDeveRetornar401() throws Exception {
        mockMvc.perform(get("/usuarios/me")).andExpect(status().isUnauthorized());

        verifyNoInteractions(buscarPerfil);
    }
}
