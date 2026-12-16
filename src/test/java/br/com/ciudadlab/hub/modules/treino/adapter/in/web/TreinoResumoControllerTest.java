package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.EvolucaoDeExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EvolucaoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ResumoMensalDeTreinoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ResumoMensalDetalhe;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.PontoDeEvolucao;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.Comparacao;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.VolumePorGrupo;
import br.com.ciudadlab.hub.shared.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TreinoResumoController.class)
@Import({SecurityConfig.class, TreinoResumoControllerTest.Urls.class})
class TreinoResumoControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID SUPINO_ID = UUID.randomUUID();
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
    private ResumoMensalDeTreinoUseCase resumoMensal;

    @MockitoBean
    private EvolucaoDeExercicioUseCase evolucao;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static ResumoMensalDetalhe resumo() {
        return new ResumoMensalDetalhe(YearMonth.of(2026, 12), 14, 52800, 236, new BigDecimal("48250.00"),
                new Comparacao(2, new BigDecimal("5130.00")),
                List.of(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2)),
                List.of(new VolumePorGrupo(GrupoMuscular.PEITO, 48, new BigDecimal("12400.00"))),
                List.of(new ResumoMensalDetalhe.Exercicio(SUPINO_ID, "Supino reto", GrupoMuscular.PEITO,
                        "Supino/0.jpg", 6, new BigDecimal("50.00"), new BigDecimal("63.3"), new BigDecimal("4.2"),
                        true)),
                List.of(new ResumoMensalDetalhe.Recorde(SUPINO_ID, "Supino reto", new BigDecimal("63.3"),
                        new BigDecimal("59.1"))));
    }

    @Test
    void semTokenRetorna401() throws Exception {
        mockMvc.perform(get("/treinos/resumo")).andExpect(status().isUnauthorized());
        verifyNoInteractions(resumoMensal);
    }

    @Test
    void resumoDoMesPedido() throws Exception {
        when(resumoMensal.executar(USUARIO_ID, YearMonth.of(2026, 12))).thenReturn(resumo());

        mockMvc.perform(get("/treinos/resumo").param("mes", "2026-12").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value("2026-12"))
                .andExpect(jsonPath("$.treinos").value(14))
                .andExpect(jsonPath("$.duracaoTotalSegundos").value(52800))
                .andExpect(jsonPath("$.series").value(236))
                .andExpect(jsonPath("$.volumeKg").value(48250.00))
                .andExpect(jsonPath("$.comparacao.treinos").value(2))
                .andExpect(jsonPath("$.comparacao.volumeKg").value(5130.00))
                .andExpect(jsonPath("$.diasComTreino[1]").value("2026-12-02"))
                .andExpect(jsonPath("$.porGrupo[0].grupoMuscular").value("PEITO"))
                .andExpect(jsonPath("$.porGrupo[0].series").value(48))
                .andExpect(jsonPath("$.exercicios[0].id").value(SUPINO_ID.toString()))
                .andExpect(jsonPath("$.exercicios[0].imagem").value(BASE + "Supino/0.jpg"))
                .andExpect(jsonPath("$.exercicios[0].forcaEstimadaKg").value(63.3))
                .andExpect(jsonPath("$.exercicios[0].variacaoForcaKg").value(4.2))
                .andExpect(jsonPath("$.exercicios[0].recorde").value(true))
                .andExpect(jsonPath("$.recordes[0].nome").value("Supino reto"))
                .andExpect(jsonPath("$.recordes[0].anteriorKg").value(59.1));
    }

    @Test
    void resumoSemMesRepassaNulo() throws Exception {
        when(resumoMensal.executar(USUARIO_ID, null)).thenReturn(resumo());

        mockMvc.perform(get("/treinos/resumo").with(usuarioLogado()))
                .andExpect(status().isOk());
    }

    @Test
    void mesInvalidoRetorna400() throws Exception {
        mockMvc.perform(get("/treinos/resumo").param("mes", "dezembro").with(usuarioLogado()))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(resumoMensal);
    }

    @Test
    void evolucaoUsaSeisMesesPorPadrao() throws Exception {
        when(evolucao.executar(USUARIO_ID, SUPINO_ID, 6)).thenReturn(new EvolucaoDetalhe(SUPINO_ID, "Supino reto",
                GrupoMuscular.PEITO, List.of(
                new PontoDeEvolucao(YearMonth.of(2026, 11), 0, null, null, BigDecimal.ZERO),
                new PontoDeEvolucao(YearMonth.of(2026, 12), 2, new BigDecimal("50.00"), new BigDecimal("63.3"),
                        new BigDecimal("1200.00")))));

        mockMvc.perform(get("/treinos/exercicios/{id}/evolucao", SUPINO_ID).with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SUPINO_ID.toString()))
                .andExpect(jsonPath("$.nome").value("Supino reto"))
                .andExpect(jsonPath("$.meses[0].mes").value("2026-11"))
                .andExpect(jsonPath("$.meses[0].vezes").value(0))
                .andExpect(jsonPath("$.meses[0].forcaEstimadaKg").isEmpty())
                .andExpect(jsonPath("$.meses[1].forcaEstimadaKg").value(63.3))
                .andExpect(jsonPath("$.meses[1].volumeKg").value(1200.00));
    }

    @Test
    void evolucaoComMesesForaDoIntervaloRetorna400() throws Exception {
        when(evolucao.executar(USUARIO_ID, SUPINO_ID, 30))
                .thenThrow(new TreinoInvalidoException("Meses deve ser entre 1 e 24"));

        mockMvc.perform(get("/treinos/exercicios/{id}/evolucao", SUPINO_ID).param("meses", "30")
                        .with(usuarioLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Meses deve ser entre 1 e 24"));
    }

    @Test
    void evolucaoDeExercicioInexistenteRetorna404() throws Exception {
        when(evolucao.executar(USUARIO_ID, SUPINO_ID, 6)).thenThrow(new ExercicioNaoEncontradoException());

        mockMvc.perform(get("/treinos/exercicios/{id}/evolucao", SUPINO_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound());
    }
}
