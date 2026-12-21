package br.com.ciudadlab.hub.modules.anotacao.application.service;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AnotacaoDetalhe;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.CriarAnotacaoComando;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.EditarAnotacaoComando;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.StatusAnotacao;
import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.anotacao.domain.exception.AnotacaoInvalidaException;
import br.com.ciudadlab.hub.modules.anotacao.domain.exception.AnotacaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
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
class AnotacaoServicesTest {

    private static final Instant AGORA = Instant.parse("2026-12-20T20:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID OUTRO_USUARIO_ID = UUID.randomUUID();

    @Mock
    private AnotacaoRepositoryPort repository;

    private final Clock clock = Clock.fixed(AGORA, ZoneOffset.UTC);
    private Anotacao anotacao;

    @BeforeEach
    void setUp() {
        anotacao = Anotacao.reconstituir(UUID.randomUUID(), USUARIO_ID, "Comprar whey", null, null,
                AGORA.minus(Duration.ofDays(1)), AGORA.minus(Duration.ofDays(1)));
    }

    private void salvarDevolvendoArgumento() {
        when(repository.salvar(any(Anotacao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    @Nested
    class Criar {

        @Test
        void deveCriarAnotacao() {
            salvarDevolvendoArgumento();
            Instant lembrete = AGORA.plus(Duration.ofHours(2));

            AnotacaoDetalhe detalhe = new CriarAnotacaoService(repository, clock)
                    .executar(new CriarAnotacaoComando(USUARIO_ID, "  Estudar Kafka ", lembrete));

            ArgumentCaptor<Anotacao> salva = ArgumentCaptor.forClass(Anotacao.class);
            verify(repository).salvar(salva.capture());
            assertThat(salva.getValue().getUsuarioId()).isEqualTo(USUARIO_ID);
            assertThat(detalhe.texto()).isEqualTo("Estudar Kafka");
            assertThat(detalhe.lembrarEm()).isEqualTo(lembrete);
            assertThat(detalhe.concluida()).isFalse();
            assertThat(detalhe.criadoEm()).isEqualTo(AGORA);
        }

        @Test
        void naoDeveSalvarAnotacaoInvalida() {
            assertThatThrownBy(() -> new CriarAnotacaoService(repository, clock)
                    .executar(new CriarAnotacaoComando(USUARIO_ID, " ", null)))
                    .isInstanceOf(AnotacaoInvalidaException.class);

            verify(repository, never()).salvar(any());
        }
    }

    @Nested
    class Editar {

        @Test
        void deveEditarAnotacaoDoUsuario() {
            when(repository.buscarPorId(anotacao.getId())).thenReturn(Optional.of(anotacao));
            salvarDevolvendoArgumento();

            AnotacaoDetalhe detalhe = new EditarAnotacaoService(repository, clock)
                    .executar(new EditarAnotacaoComando(USUARIO_ID, anotacao.getId(), "Comprar creatina", null));

            assertThat(detalhe.texto()).isEqualTo("Comprar creatina");
            assertThat(detalhe.atualizadoEm()).isEqualTo(AGORA);
        }

        @Test
        void naoDeveEditarAnotacaoDeOutroUsuario() {
            when(repository.buscarPorId(anotacao.getId())).thenReturn(Optional.of(anotacao));

            assertThatThrownBy(() -> new EditarAnotacaoService(repository, clock)
                    .executar(new EditarAnotacaoComando(OUTRO_USUARIO_ID, anotacao.getId(), "Texto", null)))
                    .isInstanceOf(AnotacaoNaoEncontradaException.class);

            verify(repository, never()).salvar(any());
        }

        @Test
        void naoDeveEditarAnotacaoInexistente() {
            UUID id = UUID.randomUUID();
            when(repository.buscarPorId(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> new EditarAnotacaoService(repository, clock)
                    .executar(new EditarAnotacaoComando(USUARIO_ID, id, "Texto", null)))
                    .isInstanceOf(AnotacaoNaoEncontradaException.class);
        }
    }

    @Nested
    class AlterarConclusao {

        @Test
        void deveConcluir() {
            when(repository.buscarPorId(anotacao.getId())).thenReturn(Optional.of(anotacao));
            salvarDevolvendoArgumento();

            AnotacaoDetalhe detalhe = new AlterarConclusaoAnotacaoService(repository, clock)
                    .executar(USUARIO_ID, anotacao.getId(), true);

            assertThat(detalhe.concluida()).isTrue();
            assertThat(detalhe.concluidaEm()).isEqualTo(AGORA);
        }

        @Test
        void deveReabrir() {
            anotacao.concluir(AGORA.minus(Duration.ofHours(1)));
            when(repository.buscarPorId(anotacao.getId())).thenReturn(Optional.of(anotacao));
            salvarDevolvendoArgumento();

            AnotacaoDetalhe detalhe = new AlterarConclusaoAnotacaoService(repository, clock)
                    .executar(USUARIO_ID, anotacao.getId(), false);

            assertThat(detalhe.concluida()).isFalse();
            assertThat(detalhe.concluidaEm()).isNull();
        }

        @Test
        void naoDeveAlterarAnotacaoDeOutroUsuario() {
            when(repository.buscarPorId(anotacao.getId())).thenReturn(Optional.of(anotacao));

            assertThatThrownBy(() -> new AlterarConclusaoAnotacaoService(repository, clock)
                    .executar(OUTRO_USUARIO_ID, anotacao.getId(), true))
                    .isInstanceOf(AnotacaoNaoEncontradaException.class);
        }
    }

    @Nested
    class Excluir {

        @Test
        void deveExcluirAnotacaoDoUsuario() {
            when(repository.buscarPorId(anotacao.getId())).thenReturn(Optional.of(anotacao));

            new ExcluirAnotacaoService(repository).executar(USUARIO_ID, anotacao.getId());

            verify(repository).excluir(anotacao);
        }

        @Test
        void naoDeveExcluirAnotacaoDeOutroUsuario() {
            when(repository.buscarPorId(anotacao.getId())).thenReturn(Optional.of(anotacao));

            assertThatThrownBy(() -> new ExcluirAnotacaoService(repository).executar(OUTRO_USUARIO_ID, anotacao.getId()))
                    .isInstanceOf(AnotacaoNaoEncontradaException.class);

            verify(repository, never()).excluir(any());
        }
    }

    @Nested
    class Listar {

        @Test
        void deveListarAbertas() {
            when(repository.listarAbertas(USUARIO_ID)).thenReturn(List.of(anotacao));

            List<AnotacaoDetalhe> abertas = new ListarAnotacoesService(repository).executar(USUARIO_ID, StatusAnotacao.ABERTAS);

            assertThat(abertas).extracting(AnotacaoDetalhe::texto).containsExactly("Comprar whey");
            verify(repository, never()).listarConcluidas(any());
        }

        @Test
        void deveListarConcluidas() {
            anotacao.concluir(AGORA);
            when(repository.listarConcluidas(USUARIO_ID)).thenReturn(List.of(anotacao));

            List<AnotacaoDetalhe> concluidas = new ListarAnotacoesService(repository)
                    .executar(USUARIO_ID, StatusAnotacao.CONCLUIDAS);

            assertThat(concluidas).singleElement().extracting(AnotacaoDetalhe::concluida).isEqualTo(true);
            verify(repository, never()).listarAbertas(any());
        }

        @Test
        void statusNuloDeveListarAbertas() {
            when(repository.listarAbertas(USUARIO_ID)).thenReturn(List.of());

            assertThat(new ListarAnotacoesService(repository).executar(USUARIO_ID, null)).isEmpty();
            verify(repository).listarAbertas(USUARIO_ID);
        }
    }
}
