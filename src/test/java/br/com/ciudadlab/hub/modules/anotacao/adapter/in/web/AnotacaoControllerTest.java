package br.com.ciudadlab.hub.modules.anotacao.adapter.in.web;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AlterarConclusaoAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AnotacaoDetalhe;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.CriarAnotacaoComando;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.CriarAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.EditarAnotacaoComando;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.EditarAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.ExcluirAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.ListarAnotacoesUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.StatusAnotacao;
import br.com.ciudadlab.hub.modules.anotacao.domain.exception.AnotacaoInvalidaException;
import br.com.ciudadlab.hub.modules.anotacao.domain.exception.AnotacaoNaoEncontradaException;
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

import java.time.Instant;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnotacaoController.class)
@Import(SecurityConfig.class)
class AnotacaoControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID ANOTACAO_ID = UUID.randomUUID();
    private static final Instant CRIADO_EM = Instant.parse("2026-12-20T20:00:00Z");
    private static final Instant LEMBRETE = Instant.parse("2026-12-21T12:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CriarAnotacaoUseCase criarAnotacao;

    @MockitoBean
    private EditarAnotacaoUseCase editarAnotacao;

    @MockitoBean
    private AlterarConclusaoAnotacaoUseCase alterarConclusao;

    @MockitoBean
    private ExcluirAnotacaoUseCase excluirAnotacao;

    @MockitoBean
    private ListarAnotacoesUseCase listarAnotacoes;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static AnotacaoDetalhe detalhe(Instant lembrarEm, Instant concluidaEm) {
        return new AnotacaoDetalhe(ANOTACAO_ID, "Estudar Kafka", lembrarEm, concluidaEm != null, concluidaEm,
                CRIADO_EM, CRIADO_EM);
    }

    @Test
    void deveCriarAnotacao() throws Exception {
        when(criarAnotacao.executar(new CriarAnotacaoComando(USUARIO_ID, "Estudar Kafka", LEMBRETE)))
                .thenReturn(detalhe(LEMBRETE, null));

        mockMvc.perform(post("/anotacoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"texto": "Estudar Kafka", "lembrarEm": "2026-12-21T12:00:00Z"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ANOTACAO_ID.toString()))
                .andExpect(jsonPath("$.texto").value("Estudar Kafka"))
                .andExpect(jsonPath("$.lembrarEm").value("2026-12-21T12:00:00Z"))
                .andExpect(jsonPath("$.concluida").value(false));
    }

    @Test
    void deveCriarAnotacaoSemLembrete() throws Exception {
        when(criarAnotacao.executar(new CriarAnotacaoComando(USUARIO_ID, "Estudar Kafka", null)))
                .thenReturn(detalhe(null, null));

        mockMvc.perform(post("/anotacoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"texto": "Estudar Kafka"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lembrarEm").doesNotExist());
    }

    @Test
    void deveRetornar400SemTexto() throws Exception {
        mockMvc.perform(post("/anotacoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.texto").value("Texto é obrigatório"));

        verifyNoInteractions(criarAnotacao);
    }

    @Test
    void deveRetornar400ParaRegraDeDominio() throws Exception {
        when(criarAnotacao.executar(any())).thenThrow(new AnotacaoInvalidaException("O lembrete não pode estar no passado"));

        mockMvc.perform(post("/anotacoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"texto": "Estudar", "lembrarEm": "2020-01-01T00:00:00Z"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O lembrete não pode estar no passado"));
    }

    @Test
    void deveListarAbertasPorPadrao() throws Exception {
        when(listarAnotacoes.executar(USUARIO_ID, StatusAnotacao.ABERTAS)).thenReturn(List.of(detalhe(null, null)));

        mockMvc.perform(get("/anotacoes").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].texto").value("Estudar Kafka"));
    }

    @Test
    void deveListarConcluidas() throws Exception {
        when(listarAnotacoes.executar(USUARIO_ID, StatusAnotacao.CONCLUIDAS))
                .thenReturn(List.of(detalhe(null, CRIADO_EM)));

        mockMvc.perform(get("/anotacoes").param("status", "CONCLUIDAS").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].concluida").value(true))
                .andExpect(jsonPath("$[0].concluidaEm").value("2026-12-20T20:00:00Z"));
    }

    @Test
    void statusInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get("/anotacoes").param("status", "TODAS").with(usuarioLogado()))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(listarAnotacoes);
    }

    @Test
    void deveEditarAnotacao() throws Exception {
        when(editarAnotacao.executar(new EditarAnotacaoComando(USUARIO_ID, ANOTACAO_ID, "Estudar Kafka", null)))
                .thenReturn(detalhe(null, null));

        mockMvc.perform(put("/anotacoes/{id}", ANOTACAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"texto": "Estudar Kafka"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texto").value("Estudar Kafka"));
    }

    @Test
    void deveConcluirAnotacao() throws Exception {
        when(alterarConclusao.executar(USUARIO_ID, ANOTACAO_ID, true)).thenReturn(detalhe(null, CRIADO_EM));

        mockMvc.perform(patch("/anotacoes/{id}/concluida", ANOTACAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"concluida": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.concluida").value(true));
    }

    @Test
    void alterarConclusaoSemCampoDeveRetornar400() throws Exception {
        mockMvc.perform(patch("/anotacoes/{id}/concluida", ANOTACAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(alterarConclusao);
    }

    @Test
    void deveExcluirAnotacao() throws Exception {
        mockMvc.perform(delete("/anotacoes/{id}", ANOTACAO_ID).with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(excluirAnotacao).executar(USUARIO_ID, ANOTACAO_ID);
    }

    @Test
    void anotacaoNaoEncontradaDeveRetornar404() throws Exception {
        doThrow(new AnotacaoNaoEncontradaException()).when(excluirAnotacao).executar(USUARIO_ID, ANOTACAO_ID);

        mockMvc.perform(delete("/anotacoes/{id}", ANOTACAO_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Anotação não encontrada"));
    }

    @Test
    void semTokenDeveRetornar401() throws Exception {
        mockMvc.perform(get("/anotacoes")).andExpect(status().isUnauthorized());
    }
}
