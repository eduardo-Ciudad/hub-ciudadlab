package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.EditarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoSessoes;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.TotalPorTipo;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessaoServicesTest {

    private static final Instant VIRADA_DO_ANO_EM_UTC = Instant.parse("2027-01-01T02:00:00Z");
    private static final Instant INICIO_DEZEMBRO_SP = Instant.parse("2026-12-01T03:00:00Z");
    private static final Instant INICIO_JANEIRO_SP = Instant.parse("2027-01-01T03:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private SessaoRepositoryPort sessaoRepository;

    private final Clock clock = Clock.fixed(VIRADA_DO_ANO_EM_UTC, ZoneOffset.UTC);
    private Sessao corrida;

    @BeforeEach
    void setUp() {
        corrida = Sessao.reconstituir(UUID.randomUUID(), USUARIO_ID, null, TipoSessao.CORRIDA, "Corrida",
                Instant.parse("2026-12-10T09:00:00Z"), Instant.parse("2026-12-10T09:30:00Z"), 1800,
                new BigDecimal("5.00"), null, Instant.parse("2026-12-10T09:31:00Z"));
    }

    @Nested
    class Editar {

        @Test
        void deveEditarSessaoDoUsuario() {
            when(sessaoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));
            when(sessaoRepository.salvar(corrida)).thenReturn(corrida);

            SessaoDetalhe detalhe = new EditarSessaoService(sessaoRepository).executar(
                    new EditarSessaoComando(USUARIO_ID, corrida.getId(), "Corrida no parque", "Chuva", new BigDecimal("6")));

            assertThat(detalhe.titulo()).isEqualTo("Corrida no parque");
            assertThat(detalhe.distanciaKm()).isEqualTo(new BigDecimal("6.00"));
        }

        @Test
        void naoDeveEditarSessaoDeOutroUsuario() {
            when(sessaoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));

            assertThatThrownBy(() -> new EditarSessaoService(sessaoRepository).executar(
                    new EditarSessaoComando(UUID.randomUUID(), corrida.getId(), "Invasão", null, null)))
                    .isInstanceOf(SessaoNaoEncontradaException.class);

            verify(sessaoRepository, never()).salvar(any());
        }
    }

    @Nested
    class Excluir {

        @Test
        void deveExcluirSessaoDoUsuario() {
            when(sessaoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));

            new ExcluirSessaoService(sessaoRepository).executar(USUARIO_ID, corrida.getId());

            verify(sessaoRepository).excluir(corrida);
        }

        @Test
        void naoDeveExcluirSessaoInexistente() {
            UUID id = UUID.randomUUID();
            when(sessaoRepository.buscarPorId(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> new ExcluirSessaoService(sessaoRepository).executar(USUARIO_ID, id))
                    .isInstanceOf(SessaoNaoEncontradaException.class);
        }
    }

    @Nested
    class Listar {

        @Test
        void deveUsarOMesInteiroNoFusoDeSaoPauloEFiltrarPorModulo() {
            when(sessaoRepository.listarPorPeriodo(USUARIO_ID, INICIO_DEZEMBRO_SP, INICIO_JANEIRO_SP,
                    EnumSet.of(TipoSessao.CORRIDA, TipoSessao.ACADEMIA, TipoSessao.OUTRO_TREINO)))
                    .thenReturn(List.of(corrida));

            List<SessaoDetalhe> resultado = new ListarSessoesService(sessaoRepository, clock)
                    .executar(USUARIO_ID, YearMonth.of(2026, 12), Modulo.FITNESS);

            assertThat(resultado).extracting(SessaoDetalhe::titulo).containsExactly("Corrida");
        }

        @Test
        void semMesEModuloDeveUsarDezembroETodosOsTipos() {
            when(sessaoRepository.listarPorPeriodo(USUARIO_ID, INICIO_DEZEMBRO_SP, INICIO_JANEIRO_SP,
                    EnumSet.allOf(TipoSessao.class))).thenReturn(List.of());

            assertThat(new ListarSessoesService(sessaoRepository, clock).executar(USUARIO_ID, null, null)).isEmpty();
        }
    }

    @Nested
    class Resumo {

        @Test
        void deveSomarOsTotaisDeCadaTipo() {
            when(sessaoRepository.totaisPorTipo(USUARIO_ID, INICIO_DEZEMBRO_SP, INICIO_JANEIRO_SP,
                    EnumSet.allOf(TipoSessao.class))).thenReturn(List.of(
                    new TotalPorTipo(TipoSessao.ESTUDO, 4, 14400, null),
                    new TotalPorTipo(TipoSessao.CORRIDA, 3, 5400, new BigDecimal("15.50"))));

            ResumoSessoes resumo = new ResumoSessoesService(sessaoRepository, clock)
                    .executar(USUARIO_ID, YearMonth.of(2026, 12), null);

            assertThat(resumo.mes()).isEqualTo(YearMonth.of(2026, 12));
            assertThat(resumo.quantidade()).isEqualTo(7);
            assertThat(resumo.segundos()).isEqualTo(19800);
            assertThat(resumo.porTipo()).extracting(r -> r.tipo()).containsExactly(TipoSessao.CORRIDA, TipoSessao.ESTUDO);
            assertThat(resumo.porTipo().get(0).distanciaKm()).isEqualByComparingTo("15.50");
        }

        @Test
        void mesSemSessoesDeveRetornarZeros() {
            when(sessaoRepository.totaisPorTipo(any(), any(), any(), any())).thenReturn(List.of());

            ResumoSessoes resumo = new ResumoSessoesService(sessaoRepository, clock)
                    .executar(USUARIO_ID, YearMonth.of(2026, 3), Modulo.ESTUDO);

            assertThat(resumo.quantidade()).isZero();
            assertThat(resumo.segundos()).isZero();
            assertThat(resumo.porTipo()).isEmpty();
            assertThat(resumo.modulo()).isEqualTo(Modulo.ESTUDO);
        }
    }
}
