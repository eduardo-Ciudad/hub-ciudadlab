package br.com.ciudadlab.hub.modules.refeicao.adapter.in.web;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.AlterarStatusRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.CriarRefeicaoComando;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.CriarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.DesmarcarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.EditarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.ExcluirRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.ListarRefeicoesUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.MarcarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDetalhe;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDoDia;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicoesDoDiaUseCase;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoDuplicadaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoInvalidaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoNaoEncontradaException;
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

import java.time.LocalDate;
import java.time.LocalTime;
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

@WebMvcTest(RefeicaoController.class)
@Import(SecurityConfig.class)
class RefeicaoControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID REFEICAO_ID = UUID.randomUUID();
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CriarRefeicaoUseCase criarRefeicao;

    @MockitoBean
    private EditarRefeicaoUseCase editarRefeicao;

    @MockitoBean
    private AlterarStatusRefeicaoUseCase alterarStatus;

    @MockitoBean
    private ExcluirRefeicaoUseCase excluirRefeicao;

    @MockitoBean
    private ListarRefeicoesUseCase listarRefeicoes;

    @MockitoBean
    private RefeicoesDoDiaUseCase refeicoesDoDia;

    @MockitoBean
    private MarcarRefeicaoUseCase marcarRefeicao;

    @MockitoBean
    private DesmarcarRefeicaoUseCase desmarcarRefeicao;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static RefeicaoDetalhe almoco(boolean ativa) {
        return new RefeicaoDetalhe(REFEICAO_ID, "Almoço", LocalTime.of(12, 0), ativa);
    }

    @Test
    void deveCriarRefeicaoComHorarioSemSegundos() throws Exception {
        when(criarRefeicao.executar(new CriarRefeicaoComando(USUARIO_ID, "Almoço", LocalTime.of(12, 0))))
                .thenReturn(almoco(true));

        mockMvc.perform(post("/refeicoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nome": "Almoço", "horario": "12:00"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(REFEICAO_ID.toString()))
                .andExpect(jsonPath("$.horario").value("12:00"))
                .andExpect(jsonPath("$.ativa").value(true));
    }

    @Test
    void deveRetornar400SemNome() throws Exception {
        mockMvc.perform(post("/refeicoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").value("Nome é obrigatório"));

        verifyNoInteractions(criarRefeicao);
    }

    @Test
    void deveRetornar400ParaRegraDeDominio() throws Exception {
        when(criarRefeicao.executar(any())).thenThrow(new RefeicaoInvalidaException("Nome deve ter no máximo 50 caracteres"));

        mockMvc.perform(post("/refeicoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nome": "Nome gigante"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Nome deve ter no máximo 50 caracteres"));
    }

    @Test
    void nomeDuplicadoDeveRetornar409() throws Exception {
        when(criarRefeicao.executar(any())).thenThrow(new RefeicaoDuplicadaException());

        mockMvc.perform(post("/refeicoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nome": "almoço"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe uma refeição com este nome"));
    }

    @Test
    void deveListarRefeicoes() throws Exception {
        when(listarRefeicoes.executar(USUARIO_ID)).thenReturn(List.of(almoco(true)));

        mockMvc.perform(get("/refeicoes").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Almoço"));
    }

    @Test
    void deveListarRefeicoesDoDia() throws Exception {
        when(refeicoesDoDia.executar(USUARIO_ID, SEXTA)).thenReturn(List.of(
                new RefeicaoDoDia(REFEICAO_ID, "Almoço", LocalTime.of(12, 0), true)));

        mockMvc.perform(get("/refeicoes/hoje").param("data", "2026-12-11").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].comeu").value(true))
                .andExpect(jsonPath("$[0].horario").value("12:00"));
    }

    @Test
    void semDataDevePassarNulo() throws Exception {
        when(refeicoesDoDia.executar(USUARIO_ID, null)).thenReturn(List.of());

        mockMvc.perform(get("/refeicoes/hoje").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deveEditarRefeicao() throws Exception {
        when(editarRefeicao.executar(any())).thenReturn(almoco(true));

        mockMvc.perform(put("/refeicoes/{id}", REFEICAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nome": "Almoço", "horario": "12:00"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornar404ParaRefeicaoNaoEncontrada() throws Exception {
        when(editarRefeicao.executar(any())).thenThrow(new RefeicaoNaoEncontradaException());

        mockMvc.perform(put("/refeicoes/{id}", REFEICAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nome": "Almoço"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Refeição não encontrada"));
    }

    @Test
    void deveDesativarRefeicao() throws Exception {
        when(alterarStatus.executar(USUARIO_ID, REFEICAO_ID, false)).thenReturn(almoco(false));

        mockMvc.perform(patch("/refeicoes/{id}/ativa", REFEICAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"ativa": false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativa").value(false));
    }

    @Test
    void deveExcluirRefeicao() throws Exception {
        mockMvc.perform(delete("/refeicoes/{id}", REFEICAO_ID).with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(excluirRefeicao).executar(USUARIO_ID, REFEICAO_ID);
    }

    @Test
    void deveMarcarEDesmarcarRefeicao() throws Exception {
        mockMvc.perform(put("/refeicoes/{id}/registros/{data}", REFEICAO_ID, "2026-12-11").with(usuarioLogado()))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/refeicoes/{id}/registros/{data}", REFEICAO_ID, "2026-12-11").with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(marcarRefeicao).executar(USUARIO_ID, REFEICAO_ID, SEXTA);
        verify(desmarcarRefeicao).executar(USUARIO_ID, REFEICAO_ID, SEXTA);
    }

    @Test
    void marcarDiaFuturoDeveRetornar400() throws Exception {
        doThrow(new RefeicaoInvalidaException("Não é possível marcar uma refeição de um dia que ainda não chegou"))
                .when(marcarRefeicao).executar(USUARIO_ID, REFEICAO_ID, SEXTA);

        mockMvc.perform(put("/refeicoes/{id}/registros/{data}", REFEICAO_ID, "2026-12-11").with(usuarioLogado()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get("/refeicoes"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(listarRefeicoes);
    }
}
