package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarFichaComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarFichaComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaResumo;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ItemFichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExerciciosIndisponiveisException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoInvalidaException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.LetraDeFichaEmUsoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.CategoriaExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FichaTreinoServicesTest {

    private static final Instant CRIACAO = Instant.parse("2026-12-10T15:00:00Z");
    private static final Instant AGORA = Instant.parse("2026-12-15T15:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID OUTRO_USUARIO_ID = UUID.randomUUID();

    @Mock
    private FichaTreinoRepositoryPort fichaRepository;

    @Mock
    private ExercicioRepositoryPort exercicioRepository;

    private final Clock clock = Clock.fixed(AGORA, ZoneOffset.UTC);

    private Exercicio supino;
    private Exercicio crucifixo;
    private Exercicio meuTriceps;
    private Exercicio doOutro;
    private FichaTreino fichaA;

    @BeforeEach
    void setUp() {
        supino = Exercicio.reconstituirCatalogo(UUID.randomUUID(), "Supino", "Barbell Bench Press", "Supino reto",
                GrupoMuscular.PEITO, Equipamento.BARRA, CategoriaExercicio.FORCA, "Supino/0.jpg", "Supino/1.jpg",
                null, CRIACAO);
        crucifixo = Exercicio.reconstituirCatalogo(UUID.randomUUID(), "Crucifixo", "Dumbbell Flyes", null,
                GrupoMuscular.PEITO, Equipamento.HALTER, CategoriaExercicio.FORCA, null, null, null, CRIACAO);
        meuTriceps = Exercicio.reconstituirProprio(UUID.randomUUID(), USUARIO_ID, "Tríceps na polia",
                GrupoMuscular.TRICEPS, Equipamento.CABO, true, CRIACAO);
        doOutro = Exercicio.reconstituirProprio(UUID.randomUUID(), OUTRO_USUARIO_ID, "Do outro",
                GrupoMuscular.PEITO, null, true, CRIACAO);
        fichaA = FichaTreino.reconstituir(UUID.randomUUID(), USUARIO_ID, "A", "Peito", null, true,
                List.of(supino.getId(), meuTriceps.getId()), CRIACAO, CRIACAO);
    }

    private void exerciciosExistentes(Exercicio... exercicios) {
        when(exercicioRepository.buscarPorIds(anyCollection())).thenAnswer(invocacao -> {
            Collection<UUID> ids = invocacao.getArgument(0);
            return List.of(exercicios).stream().filter(exercicio -> ids.contains(exercicio.getId())).toList();
        });
    }

    private void salvarDevolveOMesmo() {
        when(fichaRepository.salvar(any(FichaTreino.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    @Nested
    class Criar {

        private CriarFichaService service() {
            return new CriarFichaService(fichaRepository, exercicioRepository, clock);
        }

        @Test
        void deveCriarFichaComExerciciosNaOrdemEscolhida() {
            when(fichaRepository.existeAtivaComLetra(USUARIO_ID, "A")).thenReturn(false);
            exerciciosExistentes(supino, crucifixo, meuTriceps);
            salvarDevolveOMesmo();

            FichaDetalhe detalhe = service().executar(new CriarFichaComando(USUARIO_ID, "a", "Peito e tríceps",
                    "Foco em carga", List.of(meuTriceps.getId(), supino.getId(), crucifixo.getId())));

            ArgumentCaptor<FichaTreino> salva = ArgumentCaptor.forClass(FichaTreino.class);
            verify(fichaRepository).salvar(salva.capture());
            assertThat(salva.getValue().getUsuarioId()).isEqualTo(USUARIO_ID);
            assertThat(salva.getValue().getCriadoEm()).isEqualTo(AGORA);

            assertThat(detalhe.letra()).isEqualTo("A");
            assertThat(detalhe.titulo()).isEqualTo("Peito e tríceps");
            assertThat(detalhe.descricao()).isEqualTo("Foco em carga");
            assertThat(detalhe.exercicios()).extracting(ItemFichaDetalhe::nome)
                    .containsExactly("Tríceps na polia", "Supino reto", "Dumbbell Flyes");
            assertThat(detalhe.exercicios()).extracting(ItemFichaDetalhe::imagem)
                    .containsExactly(null, "Supino/0.jpg", null);
            assertThat(detalhe.exercicios()).allMatch(ItemFichaDetalhe::ativo);
        }

        @Test
        void naoDeveCriarComLetraJaUsada() {
            when(fichaRepository.existeAtivaComLetra(USUARIO_ID, "A")).thenReturn(true);

            assertThatThrownBy(() -> service().executar(new CriarFichaComando(USUARIO_ID, "A", "Peito", null,
                    List.of(supino.getId()))))
                    .isInstanceOf(LetraDeFichaEmUsoException.class)
                    .hasMessage("Você já tem uma ficha com a letra A");
            verify(fichaRepository, never()).salvar(any());
        }

        @Test
        void naoDeveCriarComExercicioDeOutroUsuarioOuInexistente() {
            UUID inexistente = UUID.randomUUID();
            when(fichaRepository.existeAtivaComLetra(USUARIO_ID, "A")).thenReturn(false);
            exerciciosExistentes(supino, doOutro);

            assertThatThrownBy(() -> service().executar(new CriarFichaComando(USUARIO_ID, "A", "Peito", null,
                    List.of(supino.getId(), doOutro.getId(), inexistente))))
                    .isInstanceOfSatisfying(ExerciciosIndisponiveisException.class, erro ->
                            assertThat(erro.getExercicioIds()).containsExactly(doOutro.getId(), inexistente));
            verify(fichaRepository, never()).salvar(any());
        }

        @Test
        void naoDeveCriarComExercicioDesativado() {
            meuTriceps.desativar();
            when(fichaRepository.existeAtivaComLetra(USUARIO_ID, "A")).thenReturn(false);
            exerciciosExistentes(meuTriceps);

            assertThatThrownBy(() -> service().executar(new CriarFichaComando(USUARIO_ID, "A", "Peito", null,
                    List.of(meuTriceps.getId()))))
                    .isInstanceOf(ExerciciosIndisponiveisException.class);
        }

        @Test
        void dadosInvalidosFalhamAntesDeConsultarRepositorios() {
            assertThatThrownBy(() -> service().executar(new CriarFichaComando(USUARIO_ID, "AB", "Peito", null,
                    List.of(supino.getId()))))
                    .isInstanceOf(FichaTreinoInvalidaException.class);
            verifyNoInteractions(fichaRepository, exercicioRepository);
        }
    }

    @Nested
    class Editar {

        private EditarFichaService service() {
            return new EditarFichaService(fichaRepository, exercicioRepository, clock);
        }

        @Test
        void deveEditarMantendoAMesmaLetraSemConsultarDuplicidade() {
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));
            exerciciosExistentes(supino, crucifixo);
            salvarDevolveOMesmo();

            FichaDetalhe detalhe = service().executar(new EditarFichaComando(USUARIO_ID, fichaA.getId(), "a",
                    "Peito pesado", null, List.of(crucifixo.getId(), supino.getId())));

            verify(fichaRepository, never()).existeAtivaComLetraEmOutra(any(), any(), any());
            assertThat(detalhe.titulo()).isEqualTo("Peito pesado");
            assertThat(detalhe.exercicios()).extracting(ItemFichaDetalhe::exercicioId)
                    .containsExactly(crucifixo.getId(), supino.getId());
            assertThat(fichaA.getAtualizadoEm()).isEqualTo(AGORA);
        }

        @Test
        void deveTrocarParaLetraLivre() {
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));
            when(fichaRepository.existeAtivaComLetraEmOutra(USUARIO_ID, "C", fichaA.getId())).thenReturn(false);
            exerciciosExistentes(supino);
            salvarDevolveOMesmo();

            assertThat(service().executar(new EditarFichaComando(USUARIO_ID, fichaA.getId(), "C", "Peito", null,
                    List.of(supino.getId()))).letra()).isEqualTo("C");
        }

        @Test
        void naoDeveTrocarParaLetraDeOutraFicha() {
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));
            when(fichaRepository.existeAtivaComLetraEmOutra(USUARIO_ID, "B", fichaA.getId())).thenReturn(true);

            assertThatThrownBy(() -> service().executar(new EditarFichaComando(USUARIO_ID, fichaA.getId(), "B",
                    "Peito", null, List.of(supino.getId()))))
                    .isInstanceOf(LetraDeFichaEmUsoException.class);
            assertThat(fichaA.getLetra()).isEqualTo("A");
            verify(fichaRepository, never()).salvar(any());
        }

        @Test
        void naoDeveSalvarComExercicioIndisponivel() {
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));
            exerciciosExistentes(supino, doOutro);

            assertThatThrownBy(() -> service().executar(new EditarFichaComando(USUARIO_ID, fichaA.getId(), "A",
                    "Peito", null, List.of(supino.getId(), doOutro.getId()))))
                    .isInstanceOf(ExerciciosIndisponiveisException.class);
            verify(fichaRepository, never()).salvar(any());
        }

        @Test
        void fichaDeOutroUsuarioNaoEEncontrada() {
            FichaTreino fichaDoOutro = FichaTreino.reconstituir(UUID.randomUUID(), OUTRO_USUARIO_ID, "A", "X", null,
                    true, List.of(supino.getId()), CRIACAO, CRIACAO);
            when(fichaRepository.buscarPorId(fichaDoOutro.getId())).thenReturn(Optional.of(fichaDoOutro));

            assertThatThrownBy(() -> service().executar(new EditarFichaComando(USUARIO_ID, fichaDoOutro.getId(), "A",
                    "Peito", null, List.of(supino.getId()))))
                    .isInstanceOf(FichaTreinoNaoEncontradaException.class);
        }

        @Test
        void fichaDesativadaNaoEEncontrada() {
            fichaA.desativar(CRIACAO);
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));

            assertThatThrownBy(() -> service().executar(new EditarFichaComando(USUARIO_ID, fichaA.getId(), "A",
                    "Peito", null, List.of(supino.getId()))))
                    .isInstanceOf(FichaTreinoNaoEncontradaException.class);
        }
    }

    @Nested
    class BuscarEListar {

        @Test
        void detalheMantemOrdemEMarcaExercicioDesativado() {
            meuTriceps.desativar();
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));
            exerciciosExistentes(supino, meuTriceps);

            FichaDetalhe detalhe = new BuscarFichaService(fichaRepository, exercicioRepository)
                    .executar(USUARIO_ID, fichaA.getId());

            assertThat(detalhe.exercicios()).extracting(ItemFichaDetalhe::exercicioId)
                    .containsExactly(supino.getId(), meuTriceps.getId());
            assertThat(detalhe.exercicios()).extracting(ItemFichaDetalhe::ativo).containsExactly(true, false);
        }

        @Test
        void buscarFichaInexistenteDaNaoEncontrada() {
            UUID id = UUID.randomUUID();
            when(fichaRepository.buscarPorId(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> new BuscarFichaService(fichaRepository, exercicioRepository)
                    .executar(USUARIO_ID, id))
                    .isInstanceOf(FichaTreinoNaoEncontradaException.class);
        }

        @Test
        void listarResumeQuantidadeEGruposSemRepetirNaOrdemDaFicha() {
            FichaTreino fichaB = FichaTreino.reconstituir(UUID.randomUUID(), USUARIO_ID, "B", "Peito leve", "Leve",
                    true, List.of(crucifixo.getId(), supino.getId()), CRIACAO, CRIACAO);
            when(fichaRepository.listarAtivasPorUsuario(USUARIO_ID)).thenReturn(List.of(fichaA, fichaB));
            exerciciosExistentes(supino, crucifixo, meuTriceps);

            List<FichaResumo> fichas = new ListarFichasService(fichaRepository, exercicioRepository)
                    .executar(USUARIO_ID);

            assertThat(fichas).extracting(FichaResumo::letra).containsExactly("A", "B");
            assertThat(fichas.get(0).quantidadeExercicios()).isEqualTo(2);
            assertThat(fichas.get(0).gruposMusculares()).containsExactly(GrupoMuscular.PEITO, GrupoMuscular.TRICEPS);
            assertThat(fichas.get(1).gruposMusculares()).containsExactly(GrupoMuscular.PEITO);
            verify(exercicioRepository).buscarPorIds(anyCollection());
        }

        @Test
        void listarSemFichasNaoConsultaExercicios() {
            when(fichaRepository.listarAtivasPorUsuario(USUARIO_ID)).thenReturn(List.of());

            assertThat(new ListarFichasService(fichaRepository, exercicioRepository).executar(USUARIO_ID)).isEmpty();
            verifyNoInteractions(exercicioRepository);
        }
    }

    @Nested
    class Excluir {

        @Test
        void deveDesativarEmVezDeApagar() {
            when(fichaRepository.buscarPorId(fichaA.getId())).thenReturn(Optional.of(fichaA));

            new ExcluirFichaService(fichaRepository, clock).executar(USUARIO_ID, fichaA.getId());

            assertThat(fichaA.isAtiva()).isFalse();
            assertThat(fichaA.getAtualizadoEm()).isEqualTo(AGORA);
            verify(fichaRepository).salvar(fichaA);
        }

        @Test
        void naoDeveExcluirFichaDeOutroUsuario() {
            FichaTreino fichaDoOutro = FichaTreino.reconstituir(UUID.randomUUID(), OUTRO_USUARIO_ID, "A", "X", null,
                    true, List.of(supino.getId()), CRIACAO, CRIACAO);
            when(fichaRepository.buscarPorId(fichaDoOutro.getId())).thenReturn(Optional.of(fichaDoOutro));

            assertThatThrownBy(() -> new ExcluirFichaService(fichaRepository, clock)
                    .executar(USUARIO_ID, fichaDoOutro.getId()))
                    .isInstanceOf(FichaTreinoNaoEncontradaException.class);
            assertThat(fichaDoOutro.isAtiva()).isTrue();
            verify(fichaRepository, never()).salvar(any());
        }
    }
}
