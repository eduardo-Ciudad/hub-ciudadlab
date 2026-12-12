package br.com.ciudadlab.hub.modules.sessao.adapter.in.web;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.EditarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.EditarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ExcluirSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ListarSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoPorTipo;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoSessoes;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoRegistrada;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoIdEmUsoException;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoInvalidaException;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import br.com.ciudadlab.hub.shared.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SessaoController.class)
@Import(SecurityConfig.class)
class SessaoControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID SESSAO_ID = UUID.fromString("7b1d4c7e-2f6a-4a51-9d1e-3c5b8f2a6e10");
    private static final Instant INICIO = Instant.parse("2026-12-11T09:00:00Z");
    private static final Instant FIM = Instant.parse("2026-12-11T09:40:00Z");
    private static final String CORPO_VALIDO = """
            {"id": "7b1d4c7e-2f6a-4a51-9d1e-3c5b8f2a6e10", "tipo": "CORRIDA", "titulo": "Corrida leve",
             "inicio": "2026-12-11T09:00:00Z", "fim": "2026-12-11T09:40:00Z", "duracaoSegundos": 2100,
             "distanciaKm": 5.2}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegistrarSessaoUseCase registrarSessao;

    @MockitoBean
    private EditarSessaoUseCase editarSessao;

    @MockitoBean
    private ExcluirSessaoUseCase excluirSessao;

    @MockitoBean
    private ListarSessoesUseCase listarSessoes;

    @MockitoBean
    private ResumoSessoesUseCase resumoSessoes;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static SessaoDetalhe corrida() {
        return new SessaoDetalhe(SESSAO_ID, null, TipoSessao.CORRIDA, Modulo.FITNESS, "Corrida leve", INICIO, FIM, 2100,
                new BigDecimal("5.20"), null);
    }

    @Test
    void novaSessaoDeveRetornar201() throws Exception {
        when(registrarSessao.executar(new RegistrarSessaoComando(SESSAO_ID, USUARIO_ID, null, TipoSessao.CORRIDA,
                "Corrida leve", INICIO, FIM, 2100, new BigDecimal("5.2"), null)))
                .thenReturn(new SessaoRegistrada(corrida(), true));

        mockMvc.perform(post("/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(SESSAO_ID.toString()))
                .andExpect(jsonPath("$.modulo").value("FITNESS"))
                .andExpect(jsonPath("$.duracaoSegundos").value(2100))
                .andExpect(jsonPath("$.inicio").value("2026-12-11T09:00:00Z"));
    }

    @Test
    void reenvioDoMesmoIdDeveRetornar200() throws Exception {
        when(registrarSessao.executar(any())).thenReturn(new SessaoRegistrada(corrida(), false));

        mockMvc.perform(post("/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SESSAO_ID.toString()));
    }

    @Test
    void idDeOutroUsuarioDeveRetornar409() throws Exception {
        when(registrarSessao.executar(any())).thenThrow(new SessaoIdEmUsoException());

        mockMvc.perform(post("/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void deveRetornar400ComCamposObrigatoriosSemChamarOCasoDeUso() throws Exception {
        mockMvc.perform(post("/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.id").value("O id da sessão é obrigatório"))
                .andExpect(jsonPath("$.campos.tipo").value("Tipo é obrigatório"))
                .andExpect(jsonPath("$.campos.inicio").value("Início é obrigatório"))
                .andExpect(jsonPath("$.campos.fim").value("Fim é obrigatório"));

        verifyNoInteractions(registrarSessao);
    }

    @Test
    void deveRetornar400ParaRegraDeDominio() throws Exception {
        when(registrarSessao.executar(any())).thenThrow(new SessaoInvalidaException("O fim da sessão não pode estar no futuro"));

        mockMvc.perform(post("/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O fim da sessão não pode estar no futuro"));
    }

    @Test
    void deveListarComFiltros() throws Exception {
        when(listarSessoes.executar(USUARIO_ID, YearMonth.of(2026, 12), Modulo.FITNESS)).thenReturn(List.of(corrida()));

        mockMvc.perform(get("/sessoes").param("mes", "2026-12").param("modulo", "FITNESS").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tipo").value("CORRIDA"));
    }

    @Test
    void semFiltrosDevePassarNulos() throws Exception {
        when(listarSessoes.executar(USUARIO_ID, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/sessoes").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void moduloInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get("/sessoes").param("modulo", "NATACAO").with(usuarioLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parâmetro inválido: modulo"));
    }

    @Test
    void deveRetornarResumo() throws Exception {
        when(resumoSessoes.executar(USUARIO_ID, YearMonth.of(2026, 12), null)).thenReturn(new ResumoSessoes(
                YearMonth.of(2026, 12), null, 3, 5400,
                List.of(new ResumoPorTipo(TipoSessao.CORRIDA, 3, 5400, new BigDecimal("15.50")))));

        mockMvc.perform(get("/sessoes/resumo").param("mes", "2026-12").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value("2026-12"))
                .andExpect(jsonPath("$.quantidade").value(3))
                .andExpect(jsonPath("$.segundos").value(5400))
                .andExpect(jsonPath("$.porTipo[0].tipo").value("CORRIDA"))
                .andExpect(jsonPath("$.porTipo[0].distanciaKm").value(15.50));
    }

    @Test
    void deveEditarSessao() throws Exception {
        when(editarSessao.executar(new EditarSessaoComando(USUARIO_ID, SESSAO_ID, "Corrida no parque", "Chuva",
                new BigDecimal("6")))).thenReturn(corrida());

        mockMvc.perform(patch("/sessoes/{id}", SESSAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"titulo": "Corrida no parque", "observacao": "Chuva", "distanciaKm": 6}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornar404ParaSessaoNaoEncontrada() throws Exception {
        doThrow(new SessaoNaoEncontradaException()).when(excluirSessao).executar(USUARIO_ID, SESSAO_ID);

        mockMvc.perform(delete("/sessoes/{id}", SESSAO_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Sessão não encontrada"));
    }

    @Test
    void deveExcluirSessao() throws Exception {
        mockMvc.perform(delete("/sessoes/{id}", SESSAO_ID).with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(excluirSessao).executar(USUARIO_ID, SESSAO_ID);
    }

    @Test
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get("/sessoes"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(listarSessoes);
    }
}
