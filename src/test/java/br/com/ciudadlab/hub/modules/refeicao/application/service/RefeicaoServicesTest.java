package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.CriarRefeicaoComando;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.EditarRefeicaoComando;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDetalhe;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDoDia;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RegistroRefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoDuplicadaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoInvalidaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.RegistroRefeicao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefeicaoServicesTest {

    private static final Instant SEXTA_22H30_EM_SAO_PAULO = Instant.parse("2026-12-12T01:30:00Z");
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private RefeicaoRepositoryPort refeicaoRepository;

    @Mock
    private RegistroRefeicaoRepositoryPort registroRepository;

    private final Clock clock = Clock.fixed(SEXTA_22H30_EM_SAO_PAULO, ZoneOffset.UTC);
    private Refeicao almoco;

    @BeforeEach
    void setUp() {
        almoco = Refeicao.reconstituir(UUID.randomUUID(), USUARIO_ID, "Almoço", LocalTime.of(12, 0), true,
                Instant.parse("2026-12-01T12:00:00Z"));
    }

    @Nested
    class Criar {

        @Test
        void deveCriarRefeicao() {
            when(refeicaoRepository.existeComNome(USUARIO_ID, "Café")).thenReturn(false);
            when(refeicaoRepository.salvar(any(Refeicao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

            RefeicaoDetalhe detalhe = new CriarRefeicaoService(refeicaoRepository, clock)
                    .executar(new CriarRefeicaoComando(USUARIO_ID, "  Café ", LocalTime.of(7, 0)));

            assertThat(detalhe.nome()).isEqualTo("Café");
            assertThat(detalhe.horario()).isEqualTo(LocalTime.of(7, 0));
            assertThat(detalhe.ativa()).isTrue();
        }

        @Test
        void naoDeveCriarComNomeJaUsado() {
            when(refeicaoRepository.existeComNome(USUARIO_ID, "almoço")).thenReturn(true);

            assertThatThrownBy(() -> new CriarRefeicaoService(refeicaoRepository, clock)
                    .executar(new CriarRefeicaoComando(USUARIO_ID, "almoço", null)))
                    .isInstanceOf(RefeicaoDuplicadaException.class);

            verify(refeicaoRepository, never()).salvar(any());
        }

        @Test
        void nomeInvalidoNaoDeveConsultarORepositorio() {
            assertThatThrownBy(() -> new CriarRefeicaoService(refeicaoRepository, clock)
                    .executar(new CriarRefeicaoComando(USUARIO_ID, " ", null)))
                    .isInstanceOf(RefeicaoInvalidaException.class);

            verifyNoInteractions(refeicaoRepository);
        }
    }

    @Nested
    class Editar {

        @Test
        void deveRenomearParaNomeLivre() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(refeicaoRepository.existeComNomeEmOutra(USUARIO_ID, "Almoço tardio", almoco.getId())).thenReturn(false);
            when(refeicaoRepository.salvar(almoco)).thenReturn(almoco);

            RefeicaoDetalhe detalhe = new EditarRefeicaoService(refeicaoRepository)
                    .executar(new EditarRefeicaoComando(USUARIO_ID, almoco.getId(), "Almoço tardio", LocalTime.of(14, 0)));

            assertThat(detalhe.nome()).isEqualTo("Almoço tardio");
        }

        @Test
        void deveAceitarOProprioNomeMudandoSoMaiusculasOuHorario() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(refeicaoRepository.salvar(almoco)).thenReturn(almoco);

            RefeicaoDetalhe detalhe = new EditarRefeicaoService(refeicaoRepository)
                    .executar(new EditarRefeicaoComando(USUARIO_ID, almoco.getId(), "ALMOÇO", LocalTime.of(13, 0)));

            assertThat(detalhe.horario()).isEqualTo(LocalTime.of(13, 0));
            verify(refeicaoRepository, never()).existeComNomeEmOutra(any(), any(), any());
        }

        @Test
        void naoDeveRenomearParaNomeDeOutraRefeicao() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(refeicaoRepository.existeComNomeEmOutra(USUARIO_ID, "Jantar", almoco.getId())).thenReturn(true);

            assertThatThrownBy(() -> new EditarRefeicaoService(refeicaoRepository)
                    .executar(new EditarRefeicaoComando(USUARIO_ID, almoco.getId(), "Jantar", null)))
                    .isInstanceOf(RefeicaoDuplicadaException.class);

            assertThat(almoco.getNome()).isEqualTo("Almoço");
            verify(refeicaoRepository, never()).salvar(any());
        }

        @Test
        void naoDeveEditarRefeicaoDeOutroUsuario() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));

            assertThatThrownBy(() -> new EditarRefeicaoService(refeicaoRepository)
                    .executar(new EditarRefeicaoComando(UUID.randomUUID(), almoco.getId(), "Invasão", null)))
                    .isInstanceOf(RefeicaoNaoEncontradaException.class);
        }
    }

    @Nested
    class StatusEExclusao {

        @Test
        void deveDesativarERetornarStatus() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(refeicaoRepository.salvar(almoco)).thenReturn(almoco);

            assertThat(new AlterarStatusRefeicaoService(refeicaoRepository)
                    .executar(USUARIO_ID, almoco.getId(), false).ativa()).isFalse();
        }

        @Test
        void deveExcluirRefeicaoDoUsuario() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));

            new ExcluirRefeicaoService(refeicaoRepository).executar(USUARIO_ID, almoco.getId());

            verify(refeicaoRepository).excluir(almoco);
        }

        @Test
        void naoDeveExcluirRefeicaoDeOutroUsuario() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));

            assertThatThrownBy(() -> new ExcluirRefeicaoService(refeicaoRepository).executar(UUID.randomUUID(), almoco.getId()))
                    .isInstanceOf(RefeicaoNaoEncontradaException.class);

            verify(refeicaoRepository, never()).excluir(any());
        }

        @Test
        void deveListarAsRefeicoes() {
            when(refeicaoRepository.listarPorUsuario(USUARIO_ID)).thenReturn(List.of(almoco));

            assertThat(new ListarRefeicoesService(refeicaoRepository).executar(USUARIO_ID))
                    .extracting(RefeicaoDetalhe::nome).containsExactly("Almoço");
        }
    }

    @Nested
    class DoDia {

        @Test
        void deveIndicarQuaisRefeicoesForamFeitas() {
            Refeicao jantar = Refeicao.reconstituir(UUID.randomUUID(), USUARIO_ID, "Jantar", LocalTime.of(20, 0), true,
                    Instant.parse("2026-12-01T12:00:00Z"));
            when(refeicaoRepository.listarAtivasPorUsuario(USUARIO_ID)).thenReturn(List.of(almoco, jantar));
            when(registroRepository.refeicoesRegistradasEm(List.of(almoco.getId(), jantar.getId()), SEXTA))
                    .thenReturn(Set.of(almoco.getId()));

            List<RefeicaoDoDia> resultado = new RefeicoesDoDiaService(refeicaoRepository, registroRepository, clock)
                    .executar(USUARIO_ID, null);

            assertThat(resultado).extracting(RefeicaoDoDia::nome).containsExactly("Almoço", "Jantar");
            assertThat(resultado).extracting(RefeicaoDoDia::comeu).containsExactly(true, false);
        }

        @Test
        void semRefeicoesAtivasNaoDeveConsultarRegistros() {
            when(refeicaoRepository.listarAtivasPorUsuario(USUARIO_ID)).thenReturn(List.of());

            assertThat(new RefeicoesDoDiaService(refeicaoRepository, registroRepository, clock)
                    .executar(USUARIO_ID, SEXTA)).isEmpty();
            verifyNoInteractions(registroRepository);
        }
    }

    @Nested
    class Marcacao {

        @Test
        void deveMarcarComoFeita() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(registroRepository.buscar(almoco.getId(), SEXTA)).thenReturn(Optional.empty());

            new MarcarRefeicaoService(refeicaoRepository, registroRepository, clock).executar(USUARIO_ID, almoco.getId(), SEXTA);

            ArgumentCaptor<RegistroRefeicao> captor = ArgumentCaptor.forClass(RegistroRefeicao.class);
            verify(registroRepository).salvar(captor.capture());
            assertThat(captor.getValue().getData()).isEqualTo(SEXTA);
            assertThat(captor.getValue().getRegistradoEm()).isEqualTo(SEXTA_22H30_EM_SAO_PAULO);
        }

        @Test
        void marcarDuasVezesNaoDeveDuplicar() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(registroRepository.buscar(almoco.getId(), SEXTA)).thenReturn(Optional.of(
                    RegistroRefeicao.reconstituir(UUID.randomUUID(), almoco.getId(), SEXTA, SEXTA_22H30_EM_SAO_PAULO)));

            new MarcarRefeicaoService(refeicaoRepository, registroRepository, clock).executar(USUARIO_ID, almoco.getId(), SEXTA);

            verify(registroRepository, never()).salvar(any());
        }

        @Test
        void naoDeveMarcarOSabadoAindaSendoSextaEmSaoPaulo() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(registroRepository.buscar(almoco.getId(), SEXTA.plusDays(1))).thenReturn(Optional.empty());

            assertThatThrownBy(() -> new MarcarRefeicaoService(refeicaoRepository, registroRepository, clock)
                    .executar(USUARIO_ID, almoco.getId(), SEXTA.plusDays(1)))
                    .isInstanceOf(RefeicaoInvalidaException.class);

            verify(registroRepository, never()).salvar(any());
        }

        @Test
        void deveDesmarcar() {
            RegistroRefeicao registro = RegistroRefeicao.reconstituir(UUID.randomUUID(), almoco.getId(), SEXTA,
                    SEXTA_22H30_EM_SAO_PAULO);
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(registroRepository.buscar(almoco.getId(), SEXTA)).thenReturn(Optional.of(registro));

            new DesmarcarRefeicaoService(refeicaoRepository, registroRepository).executar(USUARIO_ID, almoco.getId(), SEXTA);

            verify(registroRepository).excluir(registro);
        }

        @Test
        void desmarcarDiaNaoMarcadoNaoDeveFalhar() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));
            when(registroRepository.buscar(almoco.getId(), SEXTA)).thenReturn(Optional.empty());

            assertThatCode(() -> new DesmarcarRefeicaoService(refeicaoRepository, registroRepository)
                    .executar(USUARIO_ID, almoco.getId(), SEXTA)).doesNotThrowAnyException();
        }

        @Test
        void naoDeveMarcarRefeicaoDeOutroUsuario() {
            when(refeicaoRepository.buscarPorId(almoco.getId())).thenReturn(Optional.of(almoco));

            assertThatThrownBy(() -> new MarcarRefeicaoService(refeicaoRepository, registroRepository, clock)
                    .executar(UUID.randomUUID(), almoco.getId(), SEXTA))
                    .isInstanceOf(RefeicaoNaoEncontradaException.class);

            verifyNoInteractions(registroRepository);
        }
    }
}
