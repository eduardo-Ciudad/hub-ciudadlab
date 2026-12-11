package br.com.ciudadlab.hub.modules.financeiro.adapter.in.web;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ConsultarSaldoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.EditarTransacaoComando;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.EditarTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ExcluirTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ListarTransacoesUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.RegistrarTransacaoComando;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.RegistrarTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensal;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensalUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.SaldoAtual;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.TransacaoDetalhe;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.DataInvalidaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.TransacaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;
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
import java.time.LocalDate;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransacaoController.class)
@Import(SecurityConfig.class)
class TransacaoControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID TRANSACAO_ID = UUID.randomUUID();
    private static final String CORPO_VALIDO = """
            {"tipo": "SAIDA", "valor": 42.90, "descricao": "Mercado", "data": "2026-12-10"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegistrarTransacaoUseCase registrarTransacao;

    @MockitoBean
    private EditarTransacaoUseCase editarTransacao;

    @MockitoBean
    private ExcluirTransacaoUseCase excluirTransacao;

    @MockitoBean
    private ListarTransacoesUseCase listarTransacoes;

    @MockitoBean
    private ConsultarSaldoUseCase consultarSaldo;

    @MockitoBean
    private ResumoMensalUseCase resumoMensal;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static TransacaoDetalhe detalhe() {
        return new TransacaoDetalhe(TRANSACAO_ID, TipoTransacao.SAIDA, new BigDecimal("42.90"), "Mercado",
                LocalDate.of(2026, 12, 10));
    }

    @Test
    void deveRegistrarTransacaoComOUsuarioDoToken() throws Exception {
        when(registrarTransacao.executar(new RegistrarTransacaoComando(USUARIO_ID, TipoTransacao.SAIDA,
                new BigDecimal("42.90"), "Mercado", LocalDate.of(2026, 12, 10)))).thenReturn(detalhe());

        mockMvc.perform(post("/financeiro/transacoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(TRANSACAO_ID.toString()))
                .andExpect(jsonPath("$.tipo").value("SAIDA"))
                .andExpect(jsonPath("$.valor").value(42.90))
                .andExpect(jsonPath("$.descricao").value("Mercado"))
                .andExpect(jsonPath("$.data").value("2026-12-10"));
    }

    @Test
    void deveRetornar400ComCamposObrigatoriosSemChamarOCasoDeUso() throws Exception {
        mockMvc.perform(post("/financeiro/transacoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.tipo").value("Tipo é obrigatório"))
                .andExpect(jsonPath("$.campos.valor").value("Valor é obrigatório"))
                .andExpect(jsonPath("$.campos.descricao").value("Descrição é obrigatória"))
                .andExpect(jsonPath("$.campos.data").value("Data é obrigatória"));

        verifyNoInteractions(registrarTransacao);
    }

    @Test
    void deveRetornar400ParaTipoInexistente() throws Exception {
        mockMvc.perform(post("/financeiro/transacoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo": "INVESTIMENTO", "valor": 10, "descricao": "Teste", "data": "2026-12-10"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(registrarTransacao);
    }

    @Test
    void deveRetornar400ParaRegraDeDominio() throws Exception {
        when(registrarTransacao.executar(any())).thenThrow(new DataInvalidaException("Data não pode ser futura"));

        mockMvc.perform(post("/financeiro/transacoes").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Data não pode ser futura"));
    }

    @Test
    void deveListarTransacoesDoMesInformado() throws Exception {
        when(listarTransacoes.executar(USUARIO_ID, YearMonth.of(2026, 12))).thenReturn(List.of(detalhe()));

        mockMvc.perform(get("/financeiro/transacoes").param("mes", "2026-12").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(TRANSACAO_ID.toString()))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void semMesDevePassarNuloParaOCasoDeUso() throws Exception {
        when(listarTransacoes.executar(USUARIO_ID, null)).thenReturn(List.of());

        mockMvc.perform(get("/financeiro/transacoes").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deveRetornar400ParaMesInvalido() throws Exception {
        mockMvc.perform(get("/financeiro/transacoes").param("mes", "dezembro").with(usuarioLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parâmetro inválido: mes"));

        verifyNoInteractions(listarTransacoes);
    }

    @Test
    void deveEditarTransacao() throws Exception {
        when(editarTransacao.executar(new EditarTransacaoComando(USUARIO_ID, TRANSACAO_ID, TipoTransacao.SAIDA,
                new BigDecimal("42.90"), "Mercado", LocalDate.of(2026, 12, 10)))).thenReturn(detalhe());

        mockMvc.perform(put("/financeiro/transacoes/{id}", TRANSACAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TRANSACAO_ID.toString()));
    }

    @Test
    void deveRetornar404ParaTransacaoNaoEncontrada() throws Exception {
        when(editarTransacao.executar(any())).thenThrow(new TransacaoNaoEncontradaException());

        mockMvc.perform(put("/financeiro/transacoes/{id}", TRANSACAO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Transação não encontrada"));
    }

    @Test
    void deveRetornar400ParaIdInvalido() throws Exception {
        mockMvc.perform(delete("/financeiro/transacoes/{id}", "nao-e-uuid").with(usuarioLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parâmetro inválido: id"));
    }

    @Test
    void deveExcluirTransacao() throws Exception {
        mockMvc.perform(delete("/financeiro/transacoes/{id}", TRANSACAO_ID).with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(excluirTransacao).executar(USUARIO_ID, TRANSACAO_ID);
    }

    @Test
    void deveRetornar404AoExcluirTransacaoNaoEncontrada() throws Exception {
        doThrow(new TransacaoNaoEncontradaException()).when(excluirTransacao).executar(USUARIO_ID, TRANSACAO_ID);

        mockMvc.perform(delete("/financeiro/transacoes/{id}", TRANSACAO_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveConsultarSaldo() throws Exception {
        when(consultarSaldo.executar(USUARIO_ID)).thenReturn(new SaldoAtual(new BigDecimal("950.25")));

        mockMvc.perform(get("/financeiro/saldo").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(950.25));
    }

    @Test
    void deveRetornarResumoMensal() throws Exception {
        when(resumoMensal.executar(USUARIO_ID, YearMonth.of(2026, 12))).thenReturn(new ResumoMensal(
                YearMonth.of(2026, 12), new BigDecimal("1250.50"), new BigDecimal("300.25"), new BigDecimal("950.25"), 3));

        mockMvc.perform(get("/financeiro/resumo").param("mes", "2026-12").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value("2026-12"))
                .andExpect(jsonPath("$.entradas").value(1250.50))
                .andExpect(jsonPath("$.saidas").value(300.25))
                .andExpect(jsonPath("$.saldo").value(950.25))
                .andExpect(jsonPath("$.quantidade").value(3));
    }

    @Test
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get("/financeiro/saldo"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(consultarSaldo);
    }
}
