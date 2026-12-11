package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import br.com.ciudadlab.hub.modules.auth.application.exception.CredenciaisInvalidasException;
import br.com.ciudadlab.hub.modules.auth.application.exception.EmailJaCadastradoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.RefreshTokenInvalidoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.RegistroDesabilitadoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.SenhaFracaException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.AutenticarComando;
import br.com.ciudadlab.hub.modules.auth.application.port.in.AutenticarUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.LogoutUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RegistrarUsuarioComando;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RegistrarUsuarioUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RenovarTokenUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.TokensEmitidos;
import br.com.ciudadlab.hub.modules.auth.application.port.in.UsuarioRegistrado;
import br.com.ciudadlab.hub.shared.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegistrarUsuarioUseCase registrarUsuario;

    @MockitoBean
    private AutenticarUseCase autenticar;

    @MockitoBean
    private RenovarTokenUseCase renovarToken;

    @MockitoBean
    private LogoutUseCase logout;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void deveRegistrarUsuarioERetornar201() throws Exception {
        UUID id = UUID.randomUUID();
        when(registrarUsuario.executar(new RegistrarUsuarioComando("Eduardo", "eduardo@email.com", "senhaForte123")))
                .thenReturn(new UsuarioRegistrado(id, "Eduardo", "eduardo@email.com"));

        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Eduardo", "email": "eduardo@email.com", "senha": "senhaForte123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nome").value("Eduardo"))
                .andExpect(jsonPath("$.email").value("eduardo@email.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveRetornar409QuandoEmailJaCadastrado() throws Exception {
        when(registrarUsuario.executar(any())).thenThrow(new EmailJaCadastradoException());

        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Eduardo", "email": "eduardo@email.com", "senha": "senhaForte123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Já existe um usuário com este e-mail"));
    }

    @Test
    void deveRetornar403QuandoRegistroDesabilitado() throws Exception {
        when(registrarUsuario.executar(any())).thenThrow(new RegistroDesabilitadoException());

        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Eduardo", "email": "eduardo@email.com", "senha": "senhaForte123"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void deveRetornar400ParaRegraDeDominio() throws Exception {
        when(registrarUsuario.executar(any())).thenThrow(new SenhaFracaException(8));

        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Eduardo", "email": "eduardo@email.com", "senha": "123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("A senha deve ter pelo menos 8 caracteres"));
    }

    @Test
    void deveRetornar400ComCamposInvalidosSemChamarOCasoDeUso() throws Exception {
        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "", "email": " ", "senha": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.nome").value("Nome é obrigatório"))
                .andExpect(jsonPath("$.campos.email").value("E-mail é obrigatório"))
                .andExpect(jsonPath("$.campos.senha").value("Senha é obrigatória"));

        verifyNoInteractions(registrarUsuario);
    }

    @Test
    void deveRetornar400ParaJsonMalformado() throws Exception {
        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{nome: "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Corpo da requisição inválido"));
    }

    @Test
    void deveAutenticarERetornarTokens() throws Exception {
        when(autenticar.executar(new AutenticarComando("eduardo@email.com", "senhaForte123")))
                .thenReturn(new TokensEmitidos("access-token", "refresh-token"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "eduardo@email.com", "senha": "senhaForte123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void deveRetornar401ParaCredenciaisInvalidas() throws Exception {
        when(autenticar.executar(any())).thenThrow(new CredenciaisInvalidasException());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "eduardo@email.com", "senha": "errada"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos"));
    }

    @Test
    void deveRenovarTokens() throws Exception {
        when(renovarToken.executar("refresh-antigo")).thenReturn(new TokensEmitidos("novo-access", "novo-refresh"));

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken": "refresh-antigo"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("novo-access"))
                .andExpect(jsonPath("$.refreshToken").value("novo-refresh"));
    }

    @Test
    void deveRetornar401ParaRefreshTokenInvalido() throws Exception {
        when(renovarToken.executar("invalido")).thenThrow(new RefreshTokenInvalidoException());

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken": "invalido"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Refresh token inválido ou expirado"));
    }

    @Test
    void deveFazerLogoutERetornar204() throws Exception {
        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken": "meu-refresh"}
                                """))
                .andExpect(status().isNoContent());

        verify(logout).executar("meu-refresh");
    }

    @Test
    void deveRetornar401EmProblemDetailParaRotaProtegidaSemToken() throws Exception {
        mockMvc.perform(get("/qualquer-rota-protegida"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Autenticação necessária"));
    }
}
