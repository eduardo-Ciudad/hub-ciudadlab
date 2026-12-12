package br.com.ciudadlab.hub.modules.feed.adapter.in.web;

import br.com.ciudadlab.hub.modules.feed.application.port.in.AtividadeDoDia;
import br.com.ciudadlab.hub.modules.feed.application.port.in.Feed;
import br.com.ciudadlab.hub.modules.feed.application.port.in.MontarFeedUseCase;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.domain.model.Progresso;
import br.com.ciudadlab.hub.modules.feed.domain.model.Saudacao;
import br.com.ciudadlab.hub.shared.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FeedController.class)
@Import(SecurityConfig.class)
class FeedControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MontarFeedUseCase montarFeed;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static Feed feedDeSexta() {
        return new Feed(Saudacao.BOM_DIA, "Eduardo", SEXTA, new Progresso(2, 3),
                List.of(new CompromissoDoFeed(UUID.randomUUID(), "Corrida", "FITNESS", LocalTime.of(6, 30), true)),
                List.of(new RefeicaoDoFeed(UUID.randomUUID(), "Café", LocalTime.of(7, 0), true),
                        new RefeicaoDoFeed(UUID.randomUUID(), "Almoço", LocalTime.of(12, 0), false)),
                new AtividadeDoDia(1, 40, 0),
                new FinanceiroDoFeed(new BigDecimal("950.25"), new BigDecimal("1250.50"), new BigDecimal("300.25")));
    }

    @Test
    void deveRetornarOFeedCompleto() throws Exception {
        when(montarFeed.executar(USUARIO_ID, SEXTA)).thenReturn(feedDeSexta());

        mockMvc.perform(get("/feed").param("data", "2026-12-11")
                        .with(jwt().jwt(token -> token.subject(USUARIO_ID.toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saudacao").value("Bom dia"))
                .andExpect(jsonPath("$.nome").value("Eduardo"))
                .andExpect(jsonPath("$.data").value("2026-12-11"))
                .andExpect(jsonPath("$.diaDaSemana").value("FRIDAY"))
                .andExpect(jsonPath("$.progresso.concluidos").value(2))
                .andExpect(jsonPath("$.progresso.total").value(3))
                .andExpect(jsonPath("$.compromissos[0].titulo").value("Corrida"))
                .andExpect(jsonPath("$.compromissos[0].horario").value("06:30"))
                .andExpect(jsonPath("$.refeicoes.length()").value(2))
                .andExpect(jsonPath("$.refeicoes[1].comeu").value(false))
                .andExpect(jsonPath("$.atividadeDoDia.minutosFitness").value(40))
                .andExpect(jsonPath("$.financeiro.saldo").value(950.25));
    }

    @Test
    void semDataDevePassarNulo() throws Exception {
        when(montarFeed.executar(USUARIO_ID, null)).thenReturn(feedDeSexta());

        mockMvc.perform(get("/feed").with(jwt().jwt(token -> token.subject(USUARIO_ID.toString()))))
                .andExpect(status().isOk());
    }

    @Test
    void dataInvalidaDeveRetornar400() throws Exception {
        mockMvc.perform(get("/feed").param("data", "amanha")
                        .with(jwt().jwt(token -> token.subject(USUARIO_ID.toString()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parâmetro inválido: data"));

        verifyNoInteractions(montarFeed);
    }

    @Test
    void semTokenDeveRetornar401() throws Exception {
        mockMvc.perform(get("/feed")).andExpect(status().isUnauthorized());

        verifyNoInteractions(montarFeed);
    }
}
