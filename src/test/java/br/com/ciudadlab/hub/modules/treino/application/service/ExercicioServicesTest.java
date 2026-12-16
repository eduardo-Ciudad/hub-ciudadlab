package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarExercicioComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarExercicioComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarExerciciosConsulta;
import br.com.ciudadlab.hub.modules.treino.application.port.in.PaginaExercicios;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FiltroExercicios;
import br.com.ciudadlab.hub.modules.treino.application.port.out.PaginaDeExercicios;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioDuplicadoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEditavelException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.CategoriaExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExercicioServicesTest {

    private static final Instant AGORA = Instant.parse("2026-12-15T15:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID OUTRO_USUARIO_ID = UUID.randomUUID();

    @Mock
    private ExercicioRepositoryPort exercicioRepository;

    private final Clock clock = Clock.fixed(AGORA, ZoneOffset.UTC);

    private Exercicio supinoDoCatalogo;
    private Exercicio meuExercicio;
    private Exercicio exercicioDeOutro;

    @BeforeEach
    void setUp() {
        supinoDoCatalogo = Exercicio.reconstituirCatalogo(UUID.randomUUID(), "Barbell_Bench_Press_-_Medium_Grip",
                "Barbell Bench Press - Medium Grip", null, GrupoMuscular.PEITO, Equipamento.BARRA,
                CategoriaExercicio.FORCA, "Barbell_Bench_Press_-_Medium_Grip/0.jpg",
                "Barbell_Bench_Press_-_Medium_Grip/1.jpg", "Passo 1\nPasso 2", AGORA);
        meuExercicio = Exercicio.reconstituirProprio(UUID.randomUUID(), USUARIO_ID, "Supino na Smith",
                GrupoMuscular.PEITO, Equipamento.MAQUINA, true, AGORA);
        exercicioDeOutro = Exercicio.reconstituirProprio(UUID.randomUUID(), OUTRO_USUARIO_ID, "Do outro",
                GrupoMuscular.PEITO, null, true, AGORA);
    }

    private void salvarDevolveOMesmo() {
        when(exercicioRepository.salvar(any(Exercicio.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    @Nested
    class Listar {

        private ListarExerciciosService service() {
            return new ListarExerciciosService(exercicioRepository);
        }

        @Test
        void deveRepassarFiltrosEPaginacaoEConverterItens() {
            when(exercicioRepository.listarVisiveis(eq(USUARIO_ID), any(FiltroExercicios.class), eq(2), eq(10)))
                    .thenReturn(new PaginaDeExercicios(List.of(meuExercicio, supinoDoCatalogo), 42));

            PaginaExercicios pagina = service().executar(new ListarExerciciosConsulta(USUARIO_ID, "  supino ",
                    GrupoMuscular.PEITO, Equipamento.BARRA, 2, 10));

            ArgumentCaptor<FiltroExercicios> filtro = ArgumentCaptor.forClass(FiltroExercicios.class);
            verify(exercicioRepository).listarVisiveis(eq(USUARIO_ID), filtro.capture(), eq(2), eq(10));
            assertThat(filtro.getValue()).isEqualTo(
                    new FiltroExercicios("supino", GrupoMuscular.PEITO, Equipamento.BARRA));

            assertThat(pagina.pagina()).isEqualTo(2);
            assertThat(pagina.tamanho()).isEqualTo(10);
            assertThat(pagina.total()).isEqualTo(42);
            assertThat(pagina.itens()).extracting(ExercicioDetalhe::nome)
                    .containsExactly("Supino na Smith", "Barbell Bench Press - Medium Grip");
            assertThat(pagina.itens()).extracting(ExercicioDetalhe::proprio).containsExactly(true, false);
        }

        @Test
        void buscaEmBrancoViraSemFiltro() {
            when(exercicioRepository.listarVisiveis(eq(USUARIO_ID), any(FiltroExercicios.class), anyInt(), anyInt()))
                    .thenReturn(new PaginaDeExercicios(List.of(), 0));

            service().executar(new ListarExerciciosConsulta(USUARIO_ID, "   ", null, null, 0, 30));

            verify(exercicioRepository).listarVisiveis(USUARIO_ID, new FiltroExercicios(null, null, null), 0, 30);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, 101})
        void deveRejeitarTamanhoForaDoIntervalo(int tamanho) {
            assertThatThrownBy(() -> service().executar(
                    new ListarExerciciosConsulta(USUARIO_ID, null, null, null, 0, tamanho)))
                    .isInstanceOf(ExercicioInvalidoException.class)
                    .hasMessage("Tamanho deve ser entre 1 e 100");
            verifyNoInteractions(exercicioRepository);
        }

        @Test
        void deveAceitarTamanhoMaximo() {
            when(exercicioRepository.listarVisiveis(eq(USUARIO_ID), any(FiltroExercicios.class), eq(0), eq(100)))
                    .thenReturn(new PaginaDeExercicios(List.of(), 0));

            assertThat(service().executar(new ListarExerciciosConsulta(USUARIO_ID, null, null, null, 0, 100))
                    .tamanho()).isEqualTo(100);
        }

        @Test
        void deveRejeitarPaginaNegativa() {
            assertThatThrownBy(() -> service().executar(
                    new ListarExerciciosConsulta(USUARIO_ID, null, null, null, -1, 30)))
                    .isInstanceOf(ExercicioInvalidoException.class)
                    .hasMessage("Página não pode ser negativa");
            verifyNoInteractions(exercicioRepository);
        }
    }

    @Nested
    class Buscar {

        private BuscarExercicioService service() {
            return new BuscarExercicioService(exercicioRepository);
        }

        @Test
        void deveBuscarExercicioDoCatalogoComImagensEInstrucoes() {
            when(exercicioRepository.buscarPorId(supinoDoCatalogo.getId())).thenReturn(Optional.of(supinoDoCatalogo));

            ExercicioDetalhe detalhe = service().executar(USUARIO_ID, supinoDoCatalogo.getId());

            assertThat(detalhe.id()).isEqualTo(supinoDoCatalogo.getId());
            assertThat(detalhe.nomeOriginal()).isEqualTo("Barbell Bench Press - Medium Grip");
            assertThat(detalhe.categoria()).isEqualTo(CategoriaExercicio.FORCA);
            assertThat(detalhe.imagens()).hasSize(2);
            assertThat(detalhe.instrucoes()).containsExactly("Passo 1", "Passo 2");
            assertThat(detalhe.proprio()).isFalse();
        }

        @Test
        void deveBuscarExercicioProprio() {
            when(exercicioRepository.buscarPorId(meuExercicio.getId())).thenReturn(Optional.of(meuExercicio));

            assertThat(service().executar(USUARIO_ID, meuExercicio.getId()).proprio()).isTrue();
        }

        @Test
        void exercicioDeOutroUsuarioNaoEEncontrado() {
            when(exercicioRepository.buscarPorId(exercicioDeOutro.getId())).thenReturn(Optional.of(exercicioDeOutro));

            assertThatThrownBy(() -> service().executar(USUARIO_ID, exercicioDeOutro.getId()))
                    .isInstanceOf(ExercicioNaoEncontradoException.class);
        }

        @Test
        void exercicioDesativadoNaoEEncontrado() {
            meuExercicio.desativar();
            when(exercicioRepository.buscarPorId(meuExercicio.getId())).thenReturn(Optional.of(meuExercicio));

            assertThatThrownBy(() -> service().executar(USUARIO_ID, meuExercicio.getId()))
                    .isInstanceOf(ExercicioNaoEncontradoException.class);
        }

        @Test
        void idInexistenteNaoEEncontrado() {
            UUID id = UUID.randomUUID();
            when(exercicioRepository.buscarPorId(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service().executar(USUARIO_ID, id))
                    .isInstanceOf(ExercicioNaoEncontradoException.class);
        }
    }

    @Nested
    class Criar {

        private CriarExercicioService service() {
            return new CriarExercicioService(exercicioRepository, clock);
        }

        @Test
        void deveCriarExercicioProprio() {
            when(exercicioRepository.existeAtivoComNome(USUARIO_ID, "Supino na Smith")).thenReturn(false);
            salvarDevolveOMesmo();

            ExercicioDetalhe detalhe = service().executar(new CriarExercicioComando(USUARIO_ID, "  Supino na Smith ",
                    GrupoMuscular.PEITO, Equipamento.MAQUINA));

            ArgumentCaptor<Exercicio> salvo = ArgumentCaptor.forClass(Exercicio.class);
            verify(exercicioRepository).salvar(salvo.capture());
            assertThat(salvo.getValue().getUsuarioId()).isEqualTo(USUARIO_ID);
            assertThat(salvo.getValue().getCriadoEm()).isEqualTo(AGORA);
            assertThat(detalhe.nome()).isEqualTo("Supino na Smith");
            assertThat(detalhe.grupoMuscular()).isEqualTo(GrupoMuscular.PEITO);
            assertThat(detalhe.equipamento()).isEqualTo(Equipamento.MAQUINA);
            assertThat(detalhe.proprio()).isTrue();
        }

        @Test
        void naoDeveCriarComNomeJaUsado() {
            when(exercicioRepository.existeAtivoComNome(USUARIO_ID, "Supino na Smith")).thenReturn(true);

            assertThatThrownBy(() -> service().executar(new CriarExercicioComando(USUARIO_ID, "Supino na Smith",
                    GrupoMuscular.PEITO, null)))
                    .isInstanceOf(ExercicioDuplicadoException.class);
            verify(exercicioRepository, never()).salvar(any());
        }

        @Test
        void nomeInvalidoFalhaAntesDeConsultarORepositorio() {
            assertThatThrownBy(() -> service().executar(new CriarExercicioComando(USUARIO_ID, " ",
                    GrupoMuscular.PEITO, null)))
                    .isInstanceOf(ExercicioInvalidoException.class);
            verifyNoInteractions(exercicioRepository);
        }
    }

    @Nested
    class Editar {

        private EditarExercicioService service() {
            return new EditarExercicioService(exercicioRepository);
        }

        @Test
        void deveEditarExercicioProprio() {
            when(exercicioRepository.buscarPorId(meuExercicio.getId())).thenReturn(Optional.of(meuExercicio));
            when(exercicioRepository.existeAtivoComNomeEmOutro(USUARIO_ID, "Supino inclinado", meuExercicio.getId()))
                    .thenReturn(false);
            salvarDevolveOMesmo();

            ExercicioDetalhe detalhe = service().executar(new EditarExercicioComando(USUARIO_ID, meuExercicio.getId(),
                    "Supino inclinado", GrupoMuscular.PEITO, Equipamento.HALTER));

            assertThat(detalhe.nome()).isEqualTo("Supino inclinado");
            assertThat(detalhe.equipamento()).isEqualTo(Equipamento.HALTER);
            verify(exercicioRepository).salvar(meuExercicio);
        }

        @Test
        void manterOMesmoNomeComOutraCaixaNaoConsultaDuplicidade() {
            when(exercicioRepository.buscarPorId(meuExercicio.getId())).thenReturn(Optional.of(meuExercicio));
            salvarDevolveOMesmo();

            service().executar(new EditarExercicioComando(USUARIO_ID, meuExercicio.getId(), "SUPINO NA SMITH",
                    GrupoMuscular.PEITO, null));

            verify(exercicioRepository, never()).existeAtivoComNomeEmOutro(any(), any(), any());
            assertThat(meuExercicio.getNome()).isEqualTo("SUPINO NA SMITH");
        }

        @Test
        void naoDeveEditarParaNomeDeOutroExercicioProprio() {
            when(exercicioRepository.buscarPorId(meuExercicio.getId())).thenReturn(Optional.of(meuExercicio));
            when(exercicioRepository.existeAtivoComNomeEmOutro(USUARIO_ID, "Remada", meuExercicio.getId()))
                    .thenReturn(true);

            assertThatThrownBy(() -> service().executar(new EditarExercicioComando(USUARIO_ID, meuExercicio.getId(),
                    "Remada", GrupoMuscular.DORSAIS, null)))
                    .isInstanceOf(ExercicioDuplicadoException.class);
            verify(exercicioRepository, never()).salvar(any());
            assertThat(meuExercicio.getNome()).isEqualTo("Supino na Smith");
        }

        @Test
        void naoDeveEditarExercicioDoCatalogo() {
            when(exercicioRepository.buscarPorId(supinoDoCatalogo.getId())).thenReturn(Optional.of(supinoDoCatalogo));

            assertThatThrownBy(() -> service().executar(new EditarExercicioComando(USUARIO_ID,
                    supinoDoCatalogo.getId(), "Meu supino", GrupoMuscular.PEITO, null)))
                    .isInstanceOf(ExercicioNaoEditavelException.class);
            verify(exercicioRepository, never()).salvar(any());
        }

        @Test
        void naoDeveEditarExercicioDeOutroUsuario() {
            when(exercicioRepository.buscarPorId(exercicioDeOutro.getId())).thenReturn(Optional.of(exercicioDeOutro));

            assertThatThrownBy(() -> service().executar(new EditarExercicioComando(USUARIO_ID,
                    exercicioDeOutro.getId(), "Meu", GrupoMuscular.PEITO, null)))
                    .isInstanceOf(ExercicioNaoEncontradoException.class);
            verify(exercicioRepository, never()).salvar(any());
        }
    }

    @Nested
    class Excluir {

        private ExcluirExercicioService service() {
            return new ExcluirExercicioService(exercicioRepository);
        }

        @Test
        void deveDesativarEmVezDeApagar() {
            when(exercicioRepository.buscarPorId(meuExercicio.getId())).thenReturn(Optional.of(meuExercicio));

            service().executar(USUARIO_ID, meuExercicio.getId());

            assertThat(meuExercicio.isAtivo()).isFalse();
            verify(exercicioRepository).salvar(meuExercicio);
        }

        @Test
        void naoDeveExcluirExercicioDoCatalogo() {
            when(exercicioRepository.buscarPorId(supinoDoCatalogo.getId())).thenReturn(Optional.of(supinoDoCatalogo));

            assertThatThrownBy(() -> service().executar(USUARIO_ID, supinoDoCatalogo.getId()))
                    .isInstanceOf(ExercicioNaoEditavelException.class);
            assertThat(supinoDoCatalogo.isAtivo()).isTrue();
            verify(exercicioRepository, never()).salvar(any());
        }

        @Test
        void naoDeveExcluirExercicioDeOutroUsuario() {
            when(exercicioRepository.buscarPorId(exercicioDeOutro.getId())).thenReturn(Optional.of(exercicioDeOutro));

            assertThatThrownBy(() -> service().executar(USUARIO_ID, exercicioDeOutro.getId()))
                    .isInstanceOf(ExercicioNaoEncontradoException.class);
            assertThat(exercicioDeOutro.isAtivo()).isTrue();
        }

        @Test
        void excluirDuasVezesDaNaoEncontrado() {
            meuExercicio.desativar();
            when(exercicioRepository.buscarPorId(meuExercicio.getId())).thenReturn(Optional.of(meuExercicio));

            assertThatThrownBy(() -> service().executar(USUARIO_ID, meuExercicio.getId()))
                    .isInstanceOf(ExercicioNaoEncontradoException.class);
        }
    }
}
