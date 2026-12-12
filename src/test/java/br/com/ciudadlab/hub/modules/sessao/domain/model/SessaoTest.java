package br.com.ciudadlab.hub.modules.sessao.domain.model;

import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SessaoTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final Instant AGORA = Instant.parse("2026-12-11T10:00:00Z");
    private static final Instant INICIO = Instant.parse("2026-12-11T09:00:00Z");
    private static final Instant FIM = Instant.parse("2026-12-11T09:40:00Z");

    private Sessao corrida(Integer duracao, String distancia) {
        return Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.CORRIDA, "Corrida leve", INICIO, FIM,
                duracao, distancia == null ? null : new BigDecimal(distancia), null, AGORA);
    }

    private void deveFalhar(Runnable acao, String mensagem) {
        assertThatThrownBy(acao::run).isInstanceOf(SessaoInvalidaException.class).hasMessage(mensagem);
    }

    @Test
    void deveRegistrarComDuracaoIgualAoPeriodoQuandoNaoInformada() {
        UUID id = UUID.randomUUID();
        UUID compromissoId = UUID.randomUUID();

        Sessao sessao = Sessao.registrar(id, USUARIO_ID, compromissoId, TipoSessao.CORRIDA, "  Corrida leve ", INICIO,
                FIM, null, new BigDecimal("5.2"), "  Bom ritmo ", AGORA);

        assertThat(sessao.getId()).isEqualTo(id);
        assertThat(sessao.getCompromissoId()).isEqualTo(compromissoId);
        assertThat(sessao.getDuracaoSegundos()).isEqualTo(2400);
        assertThat(sessao.getDistanciaKm()).isEqualTo(new BigDecimal("5.20"));
        assertThat(sessao.getTitulo()).isEqualTo("Corrida leve");
        assertThat(sessao.getObservacao()).isEqualTo("Bom ritmo");
        assertThat(sessao.getModulo()).isEqualTo(Modulo.FITNESS);
        assertThat(sessao.getCriadoEm()).isEqualTo(AGORA);
        assertThat(sessao.isNew()).isTrue();
    }

    @Test
    void deveAceitarDuracaoAtivaMenorQueOPeriodoPorCausaDePausas() {
        assertThat(corrida(2100, null).getDuracaoSegundos()).isEqualTo(2100);
    }

    @Test
    void deveAceitarDuracaoAtivaIgualAoPeriodo() {
        assertThat(corrida(2400, null).getDuracaoSegundos()).isEqualTo(2400);
    }

    @Test
    void deveRejeitarDuracaoMaiorQueOPeriodo() {
        deveFalhar(() -> corrida(2401, null), "A duração ativa não pode ser maior que o período da sessão");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -10})
    void deveRejeitarDuracaoZeroOuNegativa(int duracao) {
        deveFalhar(() -> corrida(duracao, null), "A duração deve ser maior que zero");
    }

    @Test
    void deveRejeitarFimAntesOuIgualAoInicio() {
        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, null, FIM, INICIO,
                null, null, null, AGORA), "O fim deve ser depois do início");
        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, null, INICIO, INICIO,
                null, null, null, AGORA), "O fim deve ser depois do início");
    }

    @Test
    void deveRejeitarInicioOuFimNulos() {
        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, null, null, FIM,
                null, null, null, AGORA), "Início e fim são obrigatórios");
    }

    @Test
    void deveRejeitarTipoNulo() {
        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, null, null, INICIO, FIM,
                null, null, null, AGORA), "Tipo da sessão é obrigatório");
    }

    @Test
    void deveAceitarSessaoDeExatamenteDozeHoras() {
        Instant inicio = AGORA.minus(Duration.ofHours(12));

        Sessao sessao = Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, null, inicio, AGORA,
                null, null, null, AGORA);

        assertThat(sessao.getDuracaoSegundos()).isEqualTo(12 * 3600);
    }

    @Test
    void deveRejeitarSessaoComMaisDeDozeHoras() {
        Instant inicio = AGORA.minus(Duration.ofHours(12)).minusSeconds(1);

        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, null, inicio, AGORA,
                null, null, null, AGORA), "A sessão não pode passar de 12 horas");
    }

    @Test
    void deveAceitarFimAteUmMinutoNoFuturoPelaDiferencaDeRelogio() {
        Sessao sessao = Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, null, INICIO,
                AGORA.plusSeconds(60), null, null, null, AGORA);

        assertThat(sessao.getFim()).isEqualTo(AGORA.plusSeconds(60));
    }

    @Test
    void deveRejeitarFimMaisDeUmMinutoNoFuturo() {
        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, null, INICIO,
                AGORA.plusSeconds(61), null, null, null, AGORA), "O fim da sessão não pode estar no futuro");
    }

    @Test
    void deveRejeitarDistanciaForaDeCorrida() {
        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ACADEMIA, null, INICIO, FIM,
                null, BigDecimal.ONE, null, AGORA), "Distância só pode ser informada em corridas");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void deveRejeitarDistanciaZeroOuNegativa(String distancia) {
        deveFalhar(() -> corrida(null, distancia), "A distância deve ser maior que zero");
    }

    @Test
    void deveRejeitarDistanciaAcimaDeTrezentosKm() {
        deveFalhar(() -> corrida(null, "300.01"), "A distância não pode passar de 300 km");
    }

    @Test
    void deveRejeitarDistanciaComMaisDeDuasCasas() {
        deveFalhar(() -> corrida(null, "5.123"), "A distância deve ter no máximo 2 casas decimais");
    }

    @Test
    void textosVaziosDevemVirarNulos() {
        Sessao sessao = Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, "   ", INICIO, FIM,
                null, null, "", AGORA);

        assertThat(sessao.getTitulo()).isNull();
        assertThat(sessao.getObservacao()).isNull();
    }

    @Test
    void deveRejeitarTextosLongos() {
        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, "a".repeat(101),
                INICIO, FIM, null, null, null, AGORA), "O título deve ter no máximo 100 caracteres");
        deveFalhar(() -> Sessao.registrar(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.ESTUDO, null,
                INICIO, FIM, null, null, "a".repeat(501), AGORA), "A observação deve ter no máximo 500 caracteres");
    }

    @Test
    void deveEditarTituloObservacaoEDistancia() {
        Sessao sessao = corrida(null, "5");

        sessao.editar("Corrida longa", "Calor", new BigDecimal("7.5"));

        assertThat(sessao.getTitulo()).isEqualTo("Corrida longa");
        assertThat(sessao.getObservacao()).isEqualTo("Calor");
        assertThat(sessao.getDistanciaKm()).isEqualTo(new BigDecimal("7.50"));
    }

    @Test
    void edicaoInvalidaNaoDeveAlterarNada() {
        Sessao sessao = corrida(null, "5");

        assertThatThrownBy(() -> sessao.editar("Outro título", "Outra", new BigDecimal("-1")))
                .isInstanceOf(SessaoInvalidaException.class);

        assertThat(sessao.getTitulo()).isEqualTo("Corrida leve");
        assertThat(sessao.getObservacao()).isNull();
        assertThat(sessao.getDistanciaKm()).isEqualTo(new BigDecimal("5.00"));
    }

    @Test
    void devePertencerSomenteAoUsuarioQueRegistrou() {
        Sessao sessao = corrida(null, null);

        assertThat(sessao.pertenceA(USUARIO_ID)).isTrue();
        assertThat(sessao.pertenceA(UUID.randomUUID())).isFalse();
    }
}
