package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDoTreinoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.RegistrarTreinoComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.SerieDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRealizadoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRegistrado;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoTreinoDaFicha;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.RegistroDeSessaoPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.SerieAnterior;
import br.com.ciudadlab.hub.modules.treino.application.port.out.SessaoDoTreino;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.UltimaExecucao;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExerciciosIndisponiveisException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.SessaoJaRegistradaSemTreinoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.CategoriaExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.ExercicioExecutado;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaDoTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.model.SerieExecutada;
import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TreinoRealizadoServicesTest {

    private static final Instant CRIACAO = Instant.parse("2026-12-01T15:00:00Z");
    private static final Instant AGORA = Instant.parse("2026-12-15T21:00:00Z");
    private static final Instant INICIO = Instant.parse("2026-12-15T19:00:00Z");
    private static final Instant FIM = Instant.parse("2026-12-15T20:10:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID OUTRO_USUARIO_ID = UUID.randomUUID();
    private static final UUID SESSAO_ID = UUID.randomUUID();
    private static final UUID COMPROMISSO_ID = UUID.randomUUID();

    @Mock
    private TreinoRealizadoRepositoryPort treinoRepository;

    @Mock
    private FichaTreinoRepositoryPort fichaRepository;

    @Mock
    private ExercicioRepositoryPort exercicioRepository;

    @Mock
    private RegistroDeSessaoPort registroDeSessao;

    private final Clock clock = Clock.fixed(AGORA, ZoneOffset.UTC);

    private Exercicio supino;
    private Exercicio flexao;
    private Exercicio doOutro;
    private FichaTreino fichaA;

    @BeforeEach
    void setUp() {
        supino = Exercicio.reconstituirCatalogo(UUID.randomUUID(), "Supino", "Barbell Bench Press", "Supino reto",
                GrupoMuscular.PEITO, Equipamento.BARRA, CategoriaExercicio.FORCA, "Supino/0.jpg", "Supino/1.jpg",
                null, CRIACAO);
        flexao = Exercicio.reconstituirCatalogo(UUID.randomUUID(), "Pushups", "Pushups", null, GrupoMuscular.PEITO,
                Equipamento.PESO_CORPORAL, CategoriaExercicio.FORCA, null, null, null, CRIACAO);
        doOutro = Exercicio.reconstituirProprio(UUID.randomUUID(), OUTRO_USUARIO_ID, "Do outro",
                GrupoMuscular.PEITO, null, true, CRIACAO);
        fichaA = FichaTreino.reconstituir(UUID.randomUUID(), USUARIO_ID, "A", "Peito e tríceps", null, true,
                List.of(supino.getId(), flexao.getId()), CRIACAO, CRIACAO);
    }

    private void exerciciosExistentes(Exercicio... exercicios) {
        when(exercicioRepository.buscarPorIds(anyCollection())).thenAnswer(invocacao -> {
            Collection<UUID> ids = invocacao.getArgument(0);
            return List.of(exercicios).stream().filter(exercicio -> ids.contains(exercicio.getId())).toList();
        });
    }

    private static SessaoDoTreino sessao(String titulo, boolean criada) {
        return new SessaoDoTreino(SESSAO_ID, titulo, INICIO, FIM, 3900, "Pesado", criada);
    }

    private List<ExercicioExecutado> supinoEFlexao() {
        return List.of(
                new ExercicioExecutado(supino.getId(), List.of(new SerieExecutada(10, new BigDecimal("40")),
                        new SerieExecutada(8, new BigDecimal("45")))),
                new ExercicioExecutado(flexao.getId(), List.of(new SerieExecutada(20, null))));
    }

    private RegistrarTreinoComando comando(UUID fichaId, List<ExercicioExecutado> exercicios) {
        return new RegistrarTreinoComando(SESSAO_ID, USUARIO_ID, fichaId, COMPROMISSO_ID, INICIO, FIM, 3900, "Pesado",
                exercicios);
    }

    @Nested
    class Registrar {

        private RegistrarTreinoService service() {
            return new RegistrarTreinoService(treinoRepository, fichaRepository, exercicioRepository,
                    registroDeSessao, clock);
        }

        @Test
        void deveRegistrarSessaoDeAcademiaComTituloDaFichaESalvarAsSeries() {
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.empty());
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));
            exerciciosExistentes(supino, flexao);
            when(registroDeSessao.registrarAcademia(SESSAO_ID, USUARIO_ID, COMPROMISSO_ID,
                    "Treino A · Peito e tríceps", INICIO, FIM, 3900, "Pesado"))
                    .thenReturn(sessao("Treino A · Peito e tríceps", true));
            when(treinoRepository.salvar(any(TreinoRealizado.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

            TreinoRegistrado registrado = service().executar(comando(fichaA.getId(), supinoEFlexao()));

            ArgumentCaptor<TreinoRealizado> salvo = ArgumentCaptor.forClass(TreinoRealizado.class);
            verify(treinoRepository).salvar(salvo.capture());
            assertThat(salvo.getValue().getUsuarioId()).isEqualTo(USUARIO_ID);
            assertThat(salvo.getValue().getFichaLetra()).isEqualTo("A");
            assertThat(salvo.getValue().getCriadoEm()).isEqualTo(AGORA);

            TreinoRealizadoDetalhe treino = registrado.treino();
            assertThat(registrado.criado()).isTrue();
            assertThat(treino.sessaoId()).isEqualTo(SESSAO_ID);
            assertThat(treino.titulo()).isEqualTo("Treino A · Peito e tríceps");
            assertThat(treino.duracaoSegundos()).isEqualTo(3900);
            assertThat(treino.observacao()).isEqualTo("Pesado");
            assertThat(treino.volumeKg()).isEqualByComparingTo("760");
            assertThat(treino.exercicios()).extracting(ExercicioDoTreinoDetalhe::nome)
                    .containsExactly("Supino reto", "Pushups");
            assertThat(treino.exercicios().getFirst().imagem()).isEqualTo("Supino/0.jpg");
            assertThat(treino.exercicios().getFirst().volumeKg()).isEqualByComparingTo("760");
            assertThat(treino.exercicios().getFirst().series()).extracting(SerieDetalhe::numero).containsExactly(1, 2);
        }

        @Test
        void treinoSemFichaViraTreinoLivre() {
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.empty());
            exerciciosExistentes(supino, flexao);
            when(registroDeSessao.registrarAcademia(eq(SESSAO_ID), eq(USUARIO_ID), eq(COMPROMISSO_ID),
                    eq("Treino livre"), eq(INICIO), eq(FIM), eq(3900), eq("Pesado")))
                    .thenReturn(sessao("Treino livre", true));
            when(treinoRepository.salvar(any(TreinoRealizado.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

            TreinoRegistrado registrado = service().executar(comando(null, supinoEFlexao()));

            assertThat(registrado.treino().fichaId()).isNull();
            assertThat(registrado.treino().titulo()).isEqualTo("Treino livre");
            verifyNoInteractions(fichaRepository);
        }

        @Test
        void fichaDesativadaContinuaValendoParaOTreino() {
            fichaA.desativar(CRIACAO);
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.empty());
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));
            exerciciosExistentes(supino, flexao);
            when(registroDeSessao.registrarAcademia(any(), any(), any(), any(), any(), any(), any(), any()))
                    .thenReturn(sessao("Treino A · Peito e tríceps", true));
            when(treinoRepository.salvar(any(TreinoRealizado.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

            assertThat(service().executar(comando(fichaA.getId(), supinoEFlexao())).criado()).isTrue();
        }

        @Test
        void reenvioDoMesmoIdDevolveOTreinoJaGravadoSemRegistrarDeNovo() {
            TreinoRealizado existente = TreinoRealizado.registrar(SESSAO_ID, USUARIO_ID, FichaDoTreino.de(fichaA),
                    supinoEFlexao(), CRIACAO);
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.of(existente));
            when(registroDeSessao.buscar(USUARIO_ID, SESSAO_ID))
                    .thenReturn(Optional.of(sessao("Treino A · Peito e tríceps", false)));
            exerciciosExistentes(supino, flexao);

            TreinoRegistrado registrado = service().executar(comando(fichaA.getId(), supinoEFlexao()));

            assertThat(registrado.criado()).isFalse();
            assertThat(registrado.treino().exercicios()).hasSize(2);
            verify(registroDeSessao, never()).registrarAcademia(any(), any(), any(), any(), any(), any(), any(),
                    any());
            verify(treinoRepository, never()).salvar(any());
        }

        @Test
        void idDeSessaoJaRegistradaSemTreinoDa409() {
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.empty());
            exerciciosExistentes(supino, flexao);
            when(registroDeSessao.registrarAcademia(any(), any(), any(), any(), any(), any(), any(), any()))
                    .thenReturn(sessao("Corrida", false));

            assertThatThrownBy(() -> service().executar(comando(null, supinoEFlexao())))
                    .isInstanceOf(SessaoJaRegistradaSemTreinoException.class);
            verify(treinoRepository, never()).salvar(any());
        }

        @Test
        void fichaDeOutroUsuarioNaoEEncontradaENadaERegistrado() {
            FichaTreino fichaDoOutro = FichaTreino.reconstituir(UUID.randomUUID(), OUTRO_USUARIO_ID, "A", "X", null,
                    true, List.of(supino.getId()), CRIACAO, CRIACAO);
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.empty());
            when(fichaRepository.buscarPorId(fichaDoOutro.getId())).thenReturn(Optional.of(fichaDoOutro));

            assertThatThrownBy(() -> service().executar(comando(fichaDoOutro.getId(), supinoEFlexao())))
                    .isInstanceOf(FichaTreinoNaoEncontradaException.class);
            verifyNoInteractions(registroDeSessao);
        }

        @Test
        void exercicioIndisponivelNaoDeixaSessaoOrfa() {
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.empty());
            exerciciosExistentes(supino, doOutro);

            assertThatThrownBy(() -> service().executar(comando(null, List.of(
                    new ExercicioExecutado(supino.getId(), List.of(new SerieExecutada(10, BigDecimal.TEN))),
                    new ExercicioExecutado(doOutro.getId(), List.of(new SerieExecutada(10, BigDecimal.TEN)))))))
                    .isInstanceOf(ExerciciosIndisponiveisException.class);
            verifyNoInteractions(registroDeSessao);
            verify(treinoRepository, never()).salvar(any());
        }

        @Test
        void treinoInvalidoNaoDeixaSessaoOrfa() {
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service().executar(comando(null, List.of())))
                    .isInstanceOf(TreinoInvalidoException.class);
            verifyNoInteractions(registroDeSessao, exercicioRepository);
        }

        @Test
        void idDaSessaoEObrigatorio() {
            var semId = new RegistrarTreinoComando(null, USUARIO_ID, null, null, INICIO, FIM, null, null,
                    supinoEFlexao());

            assertThatThrownBy(() -> service().executar(semId))
                    .isInstanceOf(TreinoInvalidoException.class)
                    .hasMessage("O id da sessão é obrigatório");
            verifyNoInteractions(treinoRepository, registroDeSessao);
        }

        @Test
        void treinoDeOutroUsuarioComOMesmoIdSegueParaORegistroQueRecusaOId() {
            TreinoRealizado doOutroUsuario = TreinoRealizado.registrar(SESSAO_ID, OUTRO_USUARIO_ID, null,
                    supinoEFlexao(), CRIACAO);
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.of(doOutroUsuario));
            exerciciosExistentes(supino, flexao);
            when(registroDeSessao.registrarAcademia(any(), any(), any(), any(), any(), any(), any(), any()))
                    .thenThrow(new IllegalStateException("id em uso"));

            assertThatThrownBy(() -> service().executar(comando(null, supinoEFlexao())))
                    .isInstanceOf(IllegalStateException.class);
            verify(treinoRepository, never()).salvar(any());
        }
    }

    @Nested
    class Buscar {

        private BuscarTreinoRealizadoService service() {
            return new BuscarTreinoRealizadoService(treinoRepository, exercicioRepository, registroDeSessao);
        }

        @Test
        void deveMontarODetalheComDadosDaSessao() {
            TreinoRealizado treino = TreinoRealizado.registrar(SESSAO_ID, USUARIO_ID, FichaDoTreino.de(fichaA),
                    supinoEFlexao(), CRIACAO);
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.of(treino));
            when(registroDeSessao.buscar(USUARIO_ID, SESSAO_ID))
                    .thenReturn(Optional.of(sessao("Treino A · Peito e tríceps", false)));
            exerciciosExistentes(supino, flexao);

            TreinoRealizadoDetalhe detalhe = service().executar(USUARIO_ID, SESSAO_ID);

            assertThat(detalhe.fichaLetra()).isEqualTo("A");
            assertThat(detalhe.inicio()).isEqualTo(INICIO);
            assertThat(detalhe.fim()).isEqualTo(FIM);
            assertThat(detalhe.exercicios()).hasSize(2);
        }

        @Test
        void treinoDeOutroUsuarioNaoEEncontrado() {
            TreinoRealizado doOutroUsuario = TreinoRealizado.registrar(SESSAO_ID, OUTRO_USUARIO_ID, null,
                    supinoEFlexao(), CRIACAO);
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.of(doOutroUsuario));

            assertThatThrownBy(() -> service().executar(USUARIO_ID, SESSAO_ID))
                    .isInstanceOf(TreinoNaoEncontradoException.class);
            verifyNoInteractions(registroDeSessao);
        }

        @Test
        void treinoInexistenteNaoEEncontrado() {
            when(treinoRepository.buscarPorSessaoId(SESSAO_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service().executar(USUARIO_ID, SESSAO_ID))
                    .isInstanceOf(TreinoNaoEncontradoException.class);
        }
    }

    @Nested
    class Ultimo {

        private UltimoTreinoDaFichaService service() {
            return new UltimoTreinoDaFichaService(fichaRepository, exercicioRepository, treinoRepository);
        }

        @Test
        void devolveAsSeriesDaUltimaVezNaOrdemDaFichaEVazioParaExercicioNuncaFeito() {
            Instant semanaPassada = Instant.parse("2026-12-08T19:00:00Z");
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));
            exerciciosExistentes(supino, flexao);
            when(treinoRepository.ultimasExecucoes(USUARIO_ID, List.of(supino.getId(), flexao.getId())))
                    .thenReturn(List.of(new UltimaExecucao(supino.getId(), semanaPassada, List.of(
                            new SerieAnterior(1, 10, new BigDecimal("40.00")),
                            new SerieAnterior(2, 8, new BigDecimal("45.00"))))));

            UltimoTreinoDaFicha ultimo = service().executar(USUARIO_ID, fichaA.getId());

            assertThat(ultimo.fichaId()).isEqualTo(fichaA.getId());
            assertThat(ultimo.exercicios()).extracting(UltimoExercicioDetalhe::exercicioId)
                    .containsExactly(supino.getId(), flexao.getId());
            UltimoExercicioDetalhe supinoAnterior = ultimo.exercicios().getFirst();
            assertThat(supinoAnterior.ultimaVez()).isEqualTo(semanaPassada);
            assertThat(supinoAnterior.series()).extracting(SerieDetalhe::repeticoes).containsExactly(10, 8);
            assertThat(supinoAnterior.imagem()).isEqualTo("Supino/0.jpg");
            UltimoExercicioDetalhe flexaoNuncaFeita = ultimo.exercicios().get(1);
            assertThat(flexaoNuncaFeita.ultimaVez()).isNull();
            assertThat(flexaoNuncaFeita.series()).isEmpty();
        }

        @Test
        void fichaDeOutroUsuarioNaoEEncontrada() {
            FichaTreino fichaDoOutro = FichaTreino.reconstituir(UUID.randomUUID(), OUTRO_USUARIO_ID, "A", "X", null,
                    true, List.of(supino.getId()), CRIACAO, CRIACAO);
            when(fichaRepository.buscarPorId(fichaDoOutro.getId())).thenReturn(Optional.of(fichaDoOutro));

            assertThatThrownBy(() -> service().executar(USUARIO_ID, fichaDoOutro.getId()))
                    .isInstanceOf(FichaTreinoNaoEncontradaException.class);
            verifyNoInteractions(treinoRepository);
        }
    }
}
