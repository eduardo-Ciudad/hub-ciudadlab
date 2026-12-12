package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoRegistrada;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.CompromissoVinculado;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.CompromissoVinculoPort;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoIdEmUsoException;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoInvalidaException;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarSessaoServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-12T03:00:00Z");
    private static final Instant SEXTA_23H_EM_SAO_PAULO = Instant.parse("2026-12-12T02:00:00Z");
    private static final Instant SEXTA_23H40_EM_SAO_PAULO = Instant.parse("2026-12-12T02:40:00Z");
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);
    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID SESSAO_ID = UUID.randomUUID();
    private static final UUID COMPROMISSO_ID = UUID.randomUUID();

    @Mock
    private SessaoRepositoryPort sessaoRepository;

    @Mock
    private CompromissoVinculoPort compromissoVinculo;

    private RegistrarSessaoService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarSessaoService(sessaoRepository, compromissoVinculo, Clock.fixed(AGORA, ZoneOffset.UTC));
    }

    private RegistrarSessaoComando comando(UUID compromissoId, TipoSessao tipo) {
        return new RegistrarSessaoComando(SESSAO_ID, USUARIO_ID, compromissoId, tipo, "Treino", SEXTA_23H_EM_SAO_PAULO,
                SEXTA_23H40_EM_SAO_PAULO, null, null, null);
    }

    @Test
    void deveRegistrarSessaoAvulsaSemTocarNosCompromissos() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.empty());
        when(sessaoRepository.salvar(any(Sessao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        SessaoRegistrada registrada = service.executar(comando(null, TipoSessao.ACADEMIA));

        assertThat(registrada.criada()).isTrue();
        assertThat(registrada.sessao().id()).isEqualTo(SESSAO_ID);
        assertThat(registrada.sessao().duracaoSegundos()).isEqualTo(2400);
        verifyNoInteractions(compromissoVinculo);
    }

    @Test
    void reenvioDoMesmoIdDeveDevolverASessaoExistenteSemSalvar() {
        Sessao existente = Sessao.reconstituir(SESSAO_ID, USUARIO_ID, null, TipoSessao.ACADEMIA, "Treino",
                SEXTA_23H_EM_SAO_PAULO, SEXTA_23H40_EM_SAO_PAULO, 2400, null, null, AGORA);
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.of(existente));

        SessaoRegistrada registrada = service.executar(comando(null, TipoSessao.ACADEMIA));

        assertThat(registrada.criada()).isFalse();
        assertThat(registrada.sessao().id()).isEqualTo(SESSAO_ID);
        verify(sessaoRepository, never()).salvar(any());
        verifyNoInteractions(compromissoVinculo);
    }

    @Test
    void idDeSessaoDeOutroUsuarioDeveSerRecusado() {
        Sessao deOutro = Sessao.reconstituir(SESSAO_ID, UUID.randomUUID(), null, TipoSessao.ACADEMIA, null,
                SEXTA_23H_EM_SAO_PAULO, SEXTA_23H40_EM_SAO_PAULO, 2400, null, null, AGORA);
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.of(deOutro));

        assertThatThrownBy(() -> service.executar(comando(null, TipoSessao.ACADEMIA)))
                .isInstanceOf(SessaoIdEmUsoException.class);

        verify(sessaoRepository, never()).salvar(any());
    }

    @Test
    void deveConcluirOCompromissoNoDiaDoInicioEmSaoPaulo() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.empty());
        when(sessaoRepository.salvar(any(Sessao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
        when(compromissoVinculo.buscarDoUsuario(USUARIO_ID, COMPROMISSO_ID)).thenReturn(Optional.of(
                new CompromissoVinculado(COMPROMISSO_ID, Modulo.FITNESS, EnumSet.of(DayOfWeek.FRIDAY))));

        SessaoRegistrada registrada = service.executar(comando(COMPROMISSO_ID, TipoSessao.CORRIDA));

        assertThat(registrada.sessao().compromissoId()).isEqualTo(COMPROMISSO_ID);
        verify(compromissoVinculo).concluir(USUARIO_ID, COMPROMISSO_ID, SEXTA);
    }

    @Test
    void sessaoEmDiaQueOCompromissoNaoAconteceDeveSalvarSemConcluir() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.empty());
        when(sessaoRepository.salvar(any(Sessao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
        when(compromissoVinculo.buscarDoUsuario(USUARIO_ID, COMPROMISSO_ID)).thenReturn(Optional.of(
                new CompromissoVinculado(COMPROMISSO_ID, Modulo.FITNESS, EnumSet.of(DayOfWeek.SATURDAY))));

        SessaoRegistrada registrada = service.executar(comando(COMPROMISSO_ID, TipoSessao.CORRIDA));

        assertThat(registrada.criada()).isTrue();
        verify(compromissoVinculo, never()).concluir(any(), any(), any());
    }

    @Test
    void compromissoInexistenteOuDeOutroUsuarioDeveSerRecusado() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.empty());
        when(compromissoVinculo.buscarDoUsuario(USUARIO_ID, COMPROMISSO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executar(comando(COMPROMISSO_ID, TipoSessao.CORRIDA)))
                .isInstanceOf(SessaoInvalidaException.class)
                .hasMessage("Compromisso vinculado não encontrado");

        verify(sessaoRepository, never()).salvar(any());
    }

    @Test
    void compromissoDeOutroModuloDeveSerRecusado() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.empty());
        when(compromissoVinculo.buscarDoUsuario(USUARIO_ID, COMPROMISSO_ID)).thenReturn(Optional.of(
                new CompromissoVinculado(COMPROMISSO_ID, Modulo.ESTUDO, EnumSet.of(DayOfWeek.FRIDAY))));

        assertThatThrownBy(() -> service.executar(comando(COMPROMISSO_ID, TipoSessao.CORRIDA)))
                .isInstanceOf(SessaoInvalidaException.class)
                .hasMessage("O compromisso vinculado não é do mesmo módulo da sessão");

        verify(sessaoRepository, never()).salvar(any());
    }

    @Test
    void lembreteNaoPodeSerVinculadoASessao() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.empty());
        when(compromissoVinculo.buscarDoUsuario(USUARIO_ID, COMPROMISSO_ID)).thenReturn(Optional.of(
                new CompromissoVinculado(COMPROMISSO_ID, null, EnumSet.allOf(DayOfWeek.class))));

        assertThatThrownBy(() -> service.executar(comando(COMPROMISSO_ID, TipoSessao.ESTUDO)))
                .isInstanceOf(SessaoInvalidaException.class);
    }

    @Test
    void sessaoInvalidaNaoDeveConsultarCompromissoNemSalvar() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executar(new RegistrarSessaoComando(SESSAO_ID, USUARIO_ID, COMPROMISSO_ID,
                TipoSessao.ACADEMIA, null, SEXTA_23H_EM_SAO_PAULO, SEXTA_23H40_EM_SAO_PAULO, null, BigDecimal.ONE, null)))
                .isInstanceOf(SessaoInvalidaException.class)
                .hasMessage("Distância só pode ser informada em corridas");

        verifyNoInteractions(compromissoVinculo);
        verify(sessaoRepository, never()).salvar(any());
    }

    @Test
    void semIdDeveSerRecusado() {
        assertThatThrownBy(() -> service.executar(new RegistrarSessaoComando(null, USUARIO_ID, null, TipoSessao.ESTUDO,
                null, SEXTA_23H_EM_SAO_PAULO, SEXTA_23H40_EM_SAO_PAULO, null, null, null)))
                .isInstanceOf(SessaoInvalidaException.class);

        verifyNoInteractions(sessaoRepository, compromissoVinculo);
    }
}
