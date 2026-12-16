package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FiltroExercicios;
import br.com.ciudadlab.hub.modules.treino.application.port.out.PaginaDeExercicios;
import br.com.ciudadlab.hub.modules.treino.domain.model.CategoriaExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, ExercicioPersistenceAdapter.class})
class ExercicioPersistenceIntegrationTest {

    private static final Instant AGORA = Instant.parse("2026-12-15T15:00:00Z");
    private static final int TOTAL_CATALOGO = 887;
    private static final FiltroExercicios SEM_FILTRO = new FiltroExercicios(null, null, null);

    @Autowired
    private ExercicioPersistenceAdapter adapter;

    @Autowired
    private ExercicioJpaRepository repository;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private EntityManager entityManager;

    private UUID eduardo;
    private UUID outro;

    @BeforeEach
    void setUp() {
        eduardo = usuarioAdapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA)).getId();
        outro = usuarioAdapter.salvar(Usuario.novo("Outro", new Email("outro@email.com"), "hash", AGORA)).getId();
        sincronizar();
    }

    private void sincronizar() {
        entityManager.flush();
        entityManager.clear();
    }

    private Exercicio salvarProprio(UUID usuarioId, String nome, GrupoMuscular grupo, Equipamento equipamento) {
        Exercicio exercicio = adapter.salvar(Exercicio.proprio(usuarioId, nome, grupo, equipamento, AGORA));
        sincronizar();
        return exercicio;
    }

    private Exercicio doCatalogo(String codigo) {
        return entityManager.createQuery("select e from Exercicio e where e.codigoCatalogo = :codigo", Exercicio.class)
                .setParameter("codigo", codigo)
                .getSingleResult();
    }

    @Test
    void seedCarregaOCatalogoCompleto() {
        PaginaDeExercicios pagina = adapter.listarVisiveis(eduardo, SEM_FILTRO, 0, 1);

        assertThat(pagina.total()).isEqualTo(TOTAL_CATALOGO);
        assertThat(pagina.itens()).hasSize(1);
    }

    @Test
    void exercicioDoCatalogoEMapeadoCompleto() {
        Exercicio supino = doCatalogo("Barbell_Bench_Press_-_Medium_Grip");

        assertThat(supino.isCatalogo()).isTrue();
        assertThat(supino.getNome()).isEqualTo("Barbell Bench Press - Medium Grip");
        assertThat(supino.getGrupoMuscular()).isEqualTo(GrupoMuscular.PEITO);
        assertThat(supino.getEquipamento()).isEqualTo(Equipamento.BARRA);
        assertThat(supino.getCategoria()).isEqualTo(CategoriaExercicio.FORCA);
        assertThat(supino.imagens()).containsExactly(
                "Barbell_Bench_Press_-_Medium_Grip/0.jpg", "Barbell_Bench_Press_-_Medium_Grip/1.jpg");
        assertThat(supino.passosInstrucao()).hasSizeGreaterThan(1);
        assertThat(supino.isAtivo()).isTrue();
    }

    @Test
    void exercicioProprioApareceSoParaODonoEAntesDoCatalogo() {
        Exercicio meu = salvarProprio(eduardo, "Supino na Smith", GrupoMuscular.PEITO, Equipamento.MAQUINA);

        PaginaDeExercicios doEduardo = adapter.listarVisiveis(eduardo, SEM_FILTRO, 0, 3);
        PaginaDeExercicios doOutro = adapter.listarVisiveis(outro, SEM_FILTRO, 0, 3);

        assertThat(doEduardo.total()).isEqualTo(TOTAL_CATALOGO + 1);
        assertThat(doEduardo.itens().get(0).getId()).isEqualTo(meu.getId());
        assertThat(doEduardo.itens().get(1).getNome()).isEqualTo("3/4 Sit-Up");
        assertThat(doOutro.total()).isEqualTo(TOTAL_CATALOGO);
        assertThat(doOutro.itens()).extracting(Exercicio::getId).doesNotContain(meu.getId());
    }

    @Test
    void filtraPorGrupoEEquipamento() {
        PaginaDeExercicios peito = adapter.listarVisiveis(eduardo,
                new FiltroExercicios(null, GrupoMuscular.PEITO, null), 0, 100);
        PaginaDeExercicios peitoComHalter = adapter.listarVisiveis(eduardo,
                new FiltroExercicios(null, GrupoMuscular.PEITO, Equipamento.HALTER), 0, 100);

        assertThat(peito.total()).isEqualTo(85);
        assertThat(peito.itens()).allMatch(exercicio -> exercicio.getGrupoMuscular() == GrupoMuscular.PEITO);
        assertThat(peitoComHalter.total()).isEqualTo(15);
        assertThat(peitoComHalter.itens()).allMatch(exercicio -> exercicio.getEquipamento() == Equipamento.HALTER);
    }

    @Test
    void buscaIgnoraMaiusculasEEncontraExerciciosProprios() {
        salvarProprio(eduardo, "Supino Bench Press na Smith", GrupoMuscular.PEITO, Equipamento.MAQUINA);

        PaginaDeExercicios resultado = adapter.listarVisiveis(eduardo,
                new FiltroExercicios("BENCH PRESS", null, null), 0, 100);

        assertThat(resultado.total()).isEqualTo(22);
        assertThat(resultado.itens()).allMatch(exercicio -> exercicio.getNome().toLowerCase().contains("bench press"));
        assertThat(resultado.itens().get(0).getNome()).isEqualTo("Supino Bench Press na Smith");
    }

    @Test
    void buscaTrataCuringasComoTextoLiteral() {
        assertThat(adapter.listarVisiveis(eduardo, new FiltroExercicios("%", null, null), 0, 10).total()).isZero();
        assertThat(adapter.listarVisiveis(eduardo, new FiltroExercicios("_", null, null), 0, 10).total()).isZero();
    }

    @Test
    void paginacaoNaoRepeteItens() {
        PaginaDeExercicios primeira = adapter.listarVisiveis(eduardo, SEM_FILTRO, 0, 50);
        PaginaDeExercicios segunda = adapter.listarVisiveis(eduardo, SEM_FILTRO, 1, 50);

        assertThat(primeira.itens()).hasSize(50);
        assertThat(segunda.itens()).hasSize(50);
        assertThat(segunda.itens()).extracting(Exercicio::getId)
                .doesNotContainAnyElementsOf(primeira.itens().stream().map(Exercicio::getId).toList());
    }

    @Test
    void exercicioDesativadoSomeDaListagemELiberaONome() {
        Exercicio meu = salvarProprio(eduardo, "Supino na Smith", GrupoMuscular.PEITO, null);
        assertThat(adapter.existeAtivoComNome(eduardo, "SUPINO NA SMITH")).isTrue();

        Exercicio carregado = adapter.buscarPorId(meu.getId()).orElseThrow();
        carregado.desativar();
        adapter.salvar(carregado);
        sincronizar();

        assertThat(adapter.listarVisiveis(eduardo, SEM_FILTRO, 0, 1).total()).isEqualTo(TOTAL_CATALOGO);
        assertThat(adapter.existeAtivoComNome(eduardo, "Supino na Smith")).isFalse();

        salvarProprio(eduardo, "supino na smith", GrupoMuscular.PEITO, null);
        assertThat(adapter.existeAtivoComNome(eduardo, "Supino na Smith")).isTrue();
    }

    @Test
    void existeComNomeEmOutroIgnoraOProprioExercicio() {
        Exercicio supino = salvarProprio(eduardo, "Supino", GrupoMuscular.PEITO, null);
        Exercicio remada = salvarProprio(eduardo, "Remada", GrupoMuscular.DORSAIS, null);

        assertThat(adapter.existeAtivoComNomeEmOutro(eduardo, "supino", supino.getId())).isFalse();
        assertThat(adapter.existeAtivoComNomeEmOutro(eduardo, "supino", remada.getId())).isTrue();
        assertThat(adapter.existeAtivoComNome(outro, "Supino")).isFalse();
    }

    @Test
    void nomeDeExercicioDoCatalogoNaoContaComoDuplicado() {
        assertThat(adapter.existeAtivoComNome(eduardo, "Barbell Bench Press - Medium Grip")).isFalse();
    }

    @Test
    void indiceUnicoBarraNomeRepetidoDoMesmoUsuario() {
        salvarProprio(eduardo, "Supino", GrupoMuscular.PEITO, null);

        adapter.salvar(Exercicio.proprio(eduardo, "SUPINO", GrupoMuscular.PEITO, null, AGORA));

        assertThatThrownBy(() -> repository.flush()).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void mesmoNomeEmUsuariosDiferentesEPermitido() {
        salvarProprio(eduardo, "Supino", GrupoMuscular.PEITO, null);
        salvarProprio(outro, "Supino", GrupoMuscular.PEITO, null);

        assertThat(adapter.existeAtivoComNome(outro, "Supino")).isTrue();
    }

    @Test
    void bancoBarraExercicioSemOrigem() {
        assertThatThrownBy(() -> entityManager.createNativeQuery(
                        "INSERT INTO exercicio (nome, grupo_muscular, categoria) VALUES ('x', 'PEITO', 'FORCA')")
                .executeUpdate())
                .hasStackTraceContaining("ck_exercicio_origem");
    }
}
