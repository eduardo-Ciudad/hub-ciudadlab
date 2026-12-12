package br.com.ciudadlab.hub.modules.compromisso.adapter.in.web;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.AlterarStatusCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDoDia;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissosDoDiaUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CriarCompromissoComando;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CriarCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.DesmarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.EditarCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ExcluirCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ListarCompromissosUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.MarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.CompromissoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.ConclusaoInvalidaException;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.NotificacaoSemHorarioException;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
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
import java.util.Set;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.WEDNESDAY;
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

@WebMvcTest(CompromissoController.class)
@Import(SecurityConfig.class)
class CompromissoControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID COMPROMISSO_ID = UUID.randomUUID();
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);
    private static final String CORPO_VALIDO = """
            {"titulo": "Corrida", "categoria": "FITNESS", "dias": ["MONDAY", "WEDNESDAY", "FRIDAY"],
             "horario": "06:30", "notificar": true}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CriarCompromissoUseCase criarCompromisso;

    @MockitoBean
    private EditarCompromissoUseCase editarCompromisso;

    @MockitoBean
    private AlterarStatusCompromissoUseCase alterarStatus;

    @MockitoBean
    private ExcluirCompromissoUseCase excluirCompromisso;

    @MockitoBean
    private ListarCompromissosUseCase listarCompromissos;

    @MockitoBean
    private CompromissosDoDiaUseCase compromissosDoDia;

    @MockitoBean
    private MarcarConclusaoUseCase marcarConclusao;

    @MockitoBean
    private DesmarcarConclusaoUseCase desmarcarConclusao;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static CompromissoDetalhe corrida(boolean ativo) {
        return new CompromissoDetalhe(COMPROMISSO_ID, "Corrida", Categoria.FITNESS, List.of(MONDAY, WEDNESDAY, FRIDAY),
                LocalTime.of(6, 30), true, ativo);
    }

    @Test
    void deveCriarCompromisso() throws Exception {
        when(criarCompromisso.executar(new CriarCompromissoComando(USUARIO_ID, "Corrida", Categoria.FITNESS,
                Set.of(MONDAY, WEDNESDAY, FRIDAY), LocalTime.of(6, 30), true))).thenReturn(corrida(true));

        mockMvc.perform(post("/compromissos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(COMPROMISSO_ID.toString()))
                .andExpect(jsonPath("$.dias[0]").value("MONDAY"))
                .andExpect(jsonPath("$.dias.length()").value(3))
                .andExpect(jsonPath("$.horario").value("06:30"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void deveRetornar400ComCamposObrigatorios() throws Exception {
        mockMvc.perform(post("/compromissos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"titulo": "", "dias": []}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").value("Título é obrigatório"))
                .andExpect(jsonPath("$.campos.categoria").value("Categoria é obrigatória"))
                .andExpect(jsonPath("$.campos.dias").value("Escolha pelo menos um dia da semana"));

        verifyNoInteractions(criarCompromisso);
    }

    @Test
    void semNotificarNoCorpoDeveAssumirFalse() throws Exception {
        when(criarCompromisso.executar(new CriarCompromissoComando(USUARIO_ID, "Ler", Categoria.ESTUDO,
                Set.of(MONDAY), null, false))).thenReturn(corrida(true));

        mockMvc.perform(post("/compromissos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"titulo": "Ler", "categoria": "ESTUDO", "dias": ["MONDAY"]}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void deveListarHorarioDoDiaSemSegundos() throws Exception {
        when(compromissosDoDia.executar(USUARIO_ID, null)).thenReturn(List.of(
                new CompromissoDoDia(COMPROMISSO_ID, "Corrida", Categoria.FITNESS, LocalTime.of(6, 30), false)));

        mockMvc.perform(get("/compromissos/hoje").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].horario").value("06:30"));
    }

    @Test
    void deveRetornar400ParaRegraDeDominio() throws Exception {
        when(criarCompromisso.executar(any()))
                .thenThrow(new NotificacaoSemHorarioException("Para receber notificação, informe o horário"));

        mockMvc.perform(post("/compromissos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Para receber notificação, informe o horário"));
    }

    @Test
    void deveRetornar400ParaDiaDaSemanaInvalido() throws Exception {
        mockMvc.perform(post("/compromissos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"titulo": "Corrida", "categoria": "FITNESS", "dias": ["SEGUNDA"]}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(criarCompromisso);
    }

    @Test
    void deveListarCompromissos() throws Exception {
        when(listarCompromissos.executar(USUARIO_ID)).thenReturn(List.of(corrida(true)));

        mockMvc.perform(get("/compromissos").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Corrida"));
    }

    @Test
    void deveListarCompromissosDoDia() throws Exception {
        when(compromissosDoDia.executar(USUARIO_ID, SEXTA)).thenReturn(List.of(
                new CompromissoDoDia(COMPROMISSO_ID, "Corrida", Categoria.FITNESS, LocalTime.of(6, 30), true)));

        mockMvc.perform(get("/compromissos/hoje").param("data", "2026-12-11").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Corrida"))
                .andExpect(jsonPath("$[0].concluido").value(true));
    }

    @Test
    void semDataDevePassarNuloParaOCasoDeUso() throws Exception {
        when(compromissosDoDia.executar(USUARIO_ID, null)).thenReturn(List.of());

        mockMvc.perform(get("/compromissos/hoje").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deveRetornar400ParaDataInvalida() throws Exception {
        mockMvc.perform(get("/compromissos/hoje").param("data", "11/12/2026").with(usuarioLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parâmetro inválido: data"));
    }

    @Test
    void deveEditarCompromisso() throws Exception {
        when(editarCompromisso.executar(any())).thenReturn(corrida(true));

        mockMvc.perform(put("/compromissos/{id}", COMPROMISSO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Corrida"));
    }

    @Test
    void deveRetornar404ParaCompromissoNaoEncontrado() throws Exception {
        when(editarCompromisso.executar(any())).thenThrow(new CompromissoNaoEncontradoException());

        mockMvc.perform(put("/compromissos/{id}", COMPROMISSO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Compromisso não encontrado"));
    }

    @Test
    void deveDesativarCompromisso() throws Exception {
        when(alterarStatus.executar(USUARIO_ID, COMPROMISSO_ID, false)).thenReturn(corrida(false));

        mockMvc.perform(patch("/compromissos/{id}/ativo", COMPROMISSO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"ativo": false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void deveRetornar400SemOCampoAtivo() throws Exception {
        mockMvc.perform(patch("/compromissos/{id}/ativo", COMPROMISSO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(alterarStatus);
    }

    @Test
    void deveExcluirCompromisso() throws Exception {
        mockMvc.perform(delete("/compromissos/{id}", COMPROMISSO_ID).with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(excluirCompromisso).executar(USUARIO_ID, COMPROMISSO_ID);
    }

    @Test
    void deveMarcarConclusao() throws Exception {
        mockMvc.perform(put("/compromissos/{id}/conclusoes/{data}", COMPROMISSO_ID, "2026-12-11").with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(marcarConclusao).executar(USUARIO_ID, COMPROMISSO_ID, SEXTA);
    }

    @Test
    void deveRetornar400AoMarcarDiaInvalido() throws Exception {
        doThrow(new ConclusaoInvalidaException("Este compromisso não acontece neste dia da semana"))
                .when(marcarConclusao).executar(USUARIO_ID, COMPROMISSO_ID, SEXTA);

        mockMvc.perform(put("/compromissos/{id}/conclusoes/{data}", COMPROMISSO_ID, "2026-12-11").with(usuarioLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Este compromisso não acontece neste dia da semana"));
    }

    @Test
    void deveDesmarcarConclusao() throws Exception {
        mockMvc.perform(delete("/compromissos/{id}/conclusoes/{data}", COMPROMISSO_ID, "2026-12-11").with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(desmarcarConclusao).executar(USUARIO_ID, COMPROMISSO_ID, SEXTA);
    }

    @Test
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get("/compromissos"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(listarCompromissos);
    }
}
