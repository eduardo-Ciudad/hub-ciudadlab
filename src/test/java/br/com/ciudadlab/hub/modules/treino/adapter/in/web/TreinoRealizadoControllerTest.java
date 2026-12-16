package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarTreinoRealizadoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDoTreinoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.RegistrarTreinoComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.RegistrarTreinoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.SerieDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRealizadoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRegistrado;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoTreinoDaFicha;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoTreinoDaFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.SessaoJaRegistradaSemTreinoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.ExercicioExecutado;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.model.SerieExecutada;
import br.com.ciudadlab.hub.shared.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TreinoRealizadoController.class)
@Import({SecurityConfig.class, TreinoRealizadoControllerTest.Urls.class})
class TreinoRealizadoControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID SESSAO_ID = UUID.randomUUID();
    private static final UUID FICHA_ID = UUID.randomUUID();
    private static final UUID SUPINO_ID = UUID.randomUUID();
    private static final UUID FLEXAO_ID = UUID.randomUUID();
    private static final Instant INICIO = Instant.parse("2026-12-15T19:00:00Z");
    private static final Instant FIM = Instant.parse("2026-12-15T20:10:00Z");
    private static final String BASE = "https://imagens.test/exercicios/";

    @TestConfiguration
    static class Urls {

        @Bean
        UrlsDeImagem urlsDeImagem() {
            return new UrlsDeImagem(BASE);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegistrarTreinoUseCase registrarTreino;

    @MockitoBean
    private BuscarTreinoRealizadoUseCase buscarTreino;

    @MockitoBean
    private UltimoTreinoDaFichaUseCase ultimoTreino;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static TreinoRealizadoDetalhe treino() {
        return new TreinoRealizadoDetalhe(SESSAO_ID, FICHA_ID, "A", "Peito", "Treino A · Peito", INICIO, FIM, 3900,
                null, new BigDecimal("760.00"), List.of(
                new ExercicioDoTreinoDetalhe(SUPINO_ID, "Supino reto", GrupoMuscular.PEITO, "Supino/0.jpg",
                        new BigDecimal("760.00"), List.of(new SerieDetalhe(1, 10, new BigDecimal("40.00")),
                        new SerieDetalhe(2, 8, new BigDecimal("45.00")))),
                new ExercicioDoTreinoDetalhe(FLEXAO_ID, "Flexão", GrupoMuscular.PEITO, null, BigDecimal.ZERO,
                        List.of(new SerieDetalhe(1, 20, null)))));
    }

    private static String corpo() {
        return """
                {"id": "%s", "fichaId": "%s", "inicio": "2026-12-15T19:00:00Z", "fim": "2026-12-15T20:10:00Z",
                 "duracaoSegundos": 3900,
                 "exercicios": [
                   {"exercicioId": "%s", "series": [{"repeticoes": 10, "cargaKg": 40}, {"repeticoes": 8, "cargaKg": 45}]},
                   {"exercicioId": "%s", "series": [{"repeticoes": 20}]}
                 ]}
                """.formatted(SESSAO_ID, FICHA_ID, SUPINO_ID, FLEXAO_ID);
    }

    @Test
    void semTokenRetorna401() throws Exception {
        mockMvc.perform(post("/treinos/sessoes").contentType(MediaType.APPLICATION_JSON).content(corpo()))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(registrarTreino);
    }

    @Test
    void registrarNovoRetorna201ERepassaOsDados() throws Exception {
        when(registrarTreino.executar(any())).thenReturn(new TreinoRegistrado(treino(), true));

        mockMvc.perform(post("/treinos/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessaoId").value(SESSAO_ID.toString()))
                .andExpect(jsonPath("$.titulo").value("Treino A · Peito"))
                .andExpect(jsonPath("$.volumeKg").value(760.00))
                .andExpect(jsonPath("$.exercicios[0].imagem").value(BASE + "Supino/0.jpg"))
                .andExpect(jsonPath("$.exercicios[0].series[1].cargaKg").value(45.00))
                .andExpect(jsonPath("$.exercicios[1].imagem").isEmpty())
                .andExpect(jsonPath("$.exercicios[1].series[0].cargaKg").isEmpty());

        ArgumentCaptor<RegistrarTreinoComando> comando = ArgumentCaptor.forClass(RegistrarTreinoComando.class);
        verify(registrarTreino).executar(comando.capture());
        assertThat(comando.getValue().sessaoId()).isEqualTo(SESSAO_ID);
        assertThat(comando.getValue().usuarioId()).isEqualTo(USUARIO_ID);
        assertThat(comando.getValue().fichaId()).isEqualTo(FICHA_ID);
        assertThat(comando.getValue().inicio()).isEqualTo(INICIO);
        assertThat(comando.getValue().duracaoSegundos()).isEqualTo(3900);
        assertThat(comando.getValue().exercicios()).containsExactly(
                new ExercicioExecutado(SUPINO_ID, List.of(new SerieExecutada(10, new BigDecimal("40")),
                        new SerieExecutada(8, new BigDecimal("45")))),
                new ExercicioExecutado(FLEXAO_ID, List.of(new SerieExecutada(20, null))));
    }

    @Test
    void reenvioRetorna200() throws Exception {
        when(registrarTreino.executar(any())).thenReturn(new TreinoRegistrado(treino(), false));

        mockMvc.perform(post("/treinos/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo()))
                .andExpect(status().isOk());
    }

    @Test
    void registrarSemCamposObrigatoriosRetorna400() throws Exception {
        mockMvc.perform(post("/treinos/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exercicios\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.id").value("O id da sessão é obrigatório"))
                .andExpect(jsonPath("$.campos.inicio").value("Início é obrigatório"))
                .andExpect(jsonPath("$.campos.fim").value("Fim é obrigatório"))
                .andExpect(jsonPath("$.campos.exercicios").value("Registre ao menos um exercício"));
        verifyNoInteractions(registrarTreino);
    }

    @Test
    void serieSemRepeticoesRetorna400() throws Exception {
        String corpo = """
                {"id": "%s", "inicio": "2026-12-15T19:00:00Z", "fim": "2026-12-15T20:10:00Z",
                 "exercicios": [{"exercicioId": "%s", "series": [{"cargaKg": 40}]}]}
                """.formatted(SESSAO_ID, SUPINO_ID);

        mockMvc.perform(post("/treinos/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['exercicios[0].series[0].repeticoes']")
                        .value("Repetições são obrigatórias"));
        verifyNoInteractions(registrarTreino);
    }

    @Test
    void exercicioSemSeriesRetorna400() throws Exception {
        String corpo = """
                {"id": "%s", "inicio": "2026-12-15T19:00:00Z", "fim": "2026-12-15T20:10:00Z",
                 "exercicios": [{"exercicioId": "%s", "series": []}]}
                """.formatted(SESSAO_ID, SUPINO_ID);

        mockMvc.perform(post("/treinos/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['exercicios[0].series']").value("Registre ao menos uma série"));
    }

    @Test
    void treinoInvalidoNoDominioRetorna400() throws Exception {
        when(registrarTreino.executar(any()))
                .thenThrow(new TreinoInvalidoException("Repetições devem ser entre 1 e 100"));

        mockMvc.perform(post("/treinos/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Repetições devem ser entre 1 e 100"));
    }

    @Test
    void sessaoJaRegistradaSemTreinoRetorna409() throws Exception {
        when(registrarTreino.executar(any())).thenThrow(new SessaoJaRegistradaSemTreinoException());

        mockMvc.perform(post("/treinos/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Esta sessão já foi registrada sem treino"));
    }

    @Test
    void fichaInexistenteRetorna404() throws Exception {
        when(registrarTreino.executar(any())).thenThrow(new FichaTreinoNaoEncontradaException());

        mockMvc.perform(post("/treinos/sessoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo()))
                .andExpect(status().isNotFound());
    }

    @Test
    void buscarRetornaTreino() throws Exception {
        when(buscarTreino.executar(USUARIO_ID, SESSAO_ID)).thenReturn(treino());

        mockMvc.perform(get("/treinos/sessoes/{id}", SESSAO_ID).with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fichaLetra").value("A"))
                .andExpect(jsonPath("$.duracaoSegundos").value(3900))
                .andExpect(jsonPath("$.exercicios.length()").value(2));
    }

    @Test
    void buscarInexistenteRetorna404() throws Exception {
        when(buscarTreino.executar(USUARIO_ID, SESSAO_ID)).thenThrow(new TreinoNaoEncontradoException());

        mockMvc.perform(get("/treinos/sessoes/{id}", SESSAO_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Treino não encontrado"));
    }

    @Test
    void ultimoRetornaSeriesAnteriores() throws Exception {
        Instant semanaPassada = Instant.parse("2026-12-08T19:00:00Z");
        when(ultimoTreino.executar(USUARIO_ID, FICHA_ID)).thenReturn(new UltimoTreinoDaFicha(FICHA_ID, List.of(
                new UltimoExercicioDetalhe(SUPINO_ID, "Supino reto", GrupoMuscular.PEITO, "Supino/0.jpg",
                        semanaPassada, List.of(new SerieDetalhe(1, 10, new BigDecimal("40.00")))),
                new UltimoExercicioDetalhe(FLEXAO_ID, "Flexão", GrupoMuscular.PEITO, null, null, List.of()))));

        mockMvc.perform(get("/treinos/{fichaId}/ultimo", FICHA_ID).with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fichaId").value(FICHA_ID.toString()))
                .andExpect(jsonPath("$.exercicios[0].imagem").value(BASE + "Supino/0.jpg"))
                .andExpect(jsonPath("$.exercicios[0].ultimaVez").isNotEmpty())
                .andExpect(jsonPath("$.exercicios[0].series[0].repeticoes").value(10))
                .andExpect(jsonPath("$.exercicios[1].ultimaVez").isEmpty())
                .andExpect(jsonPath("$.exercicios[1].series").isEmpty());
    }

    @Test
    void ultimoDeFichaInexistenteRetorna404() throws Exception {
        when(ultimoTreino.executar(USUARIO_ID, FICHA_ID)).thenThrow(new FichaTreinoNaoEncontradaException());

        mockMvc.perform(get("/treinos/{fichaId}/ultimo", FICHA_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound());
    }
}
