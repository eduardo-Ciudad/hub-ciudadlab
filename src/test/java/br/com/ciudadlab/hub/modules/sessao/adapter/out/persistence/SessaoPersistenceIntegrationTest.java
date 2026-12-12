package br.com.ciudadlab.hub.modules.sessao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.modules.compromisso.adapter.out.persistence.CompromissoPersistenceAdapter;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.DiasDaSemana;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.TotalPorTipo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, CompromissoPersistenceAdapter.class,
        SessaoPersistenceAdapter.class})
class SessaoPersistenceIntegrationTest {

    private static final Instant AGORA = Instant.parse("2027-01-01T12:00:00Z");
    private static final Instant INICIO_DEZEMBRO_SP = Instant.parse("2026-12-01T03:00:00Z");
    private static final Instant INICIO_JANEIRO_SP = Instant.parse("2027-01-01T03:00:00Z");

    @Autowired
    private SessaoPersistenceAdapter adapter;

    @Autowired
    private SessaoJpaRepository repository;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private CompromissoPersistenceAdapter compromissoAdapter;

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

    private Sessao salvar(UUID usuarioId, UUID compromissoId, TipoSessao tipo, String inicio, int minutos, String distancia) {
        Instant comeco = Instant.parse(inicio);
        return adapter.salvar(Sessao.registrar(UUID.randomUUID(), usuarioId, compromissoId, tipo, tipo.name(), comeco,
                comeco.plusSeconds(minutos * 60L), null, distancia == null ? null : new BigDecimal(distancia), null, AGORA));
    }

    @Test
    void deveSalvarComOIdGeradoPeloAppELerTodosOsCampos() {
        Sessao salva = salvar(eduardo, null, TipoSessao.CORRIDA, "2026-12-10T09:00:00Z", 40, "5.20");
        sincronizar();

        Sessao lida = adapter.buscarPorId(salva.getId()).orElseThrow();

        assertThat(lida.getTipo()).isEqualTo(TipoSessao.CORRIDA);
        assertThat(lida.getInicio()).isEqualTo(Instant.parse("2026-12-10T09:00:00Z"));
        assertThat(lida.getDuracaoSegundos()).isEqualTo(2400);
        assertThat(lida.getDistanciaKm()).isEqualByComparingTo("5.20");
    }

    @Test
    void sessaoAs23h30DoUltimoDiaDoMesEmSaoPauloDeveFicarNoMesCerto() {
        salvar(eduardo, null, TipoSessao.ESTUDO, "2026-12-01T02:30:00Z", 30, null);
        salvar(eduardo, null, TipoSessao.ESTUDO, "2027-01-01T02:30:00Z", 30, null);
        sincronizar();

        List<Sessao> dezembro = adapter.listarPorPeriodo(eduardo, INICIO_DEZEMBRO_SP, INICIO_JANEIRO_SP,
                EnumSet.allOf(TipoSessao.class));

        assertThat(dezembro).extracting(Sessao::getInicio).containsExactly(Instant.parse("2027-01-01T02:30:00Z"));
    }

    @Test
    void deveListarDoMaisRecenteFiltrandoTiposEUsuario() {
        salvar(eduardo, null, TipoSessao.CORRIDA, "2026-12-05T09:00:00Z", 30, null);
        salvar(eduardo, null, TipoSessao.ACADEMIA, "2026-12-08T09:00:00Z", 60, null);
        salvar(eduardo, null, TipoSessao.ESTUDO, "2026-12-09T20:00:00Z", 90, null);
        salvar(outro, null, TipoSessao.CORRIDA, "2026-12-07T09:00:00Z", 30, null);
        sincronizar();

        List<Sessao> fitness = adapter.listarPorPeriodo(eduardo, INICIO_DEZEMBRO_SP, INICIO_JANEIRO_SP,
                EnumSet.of(TipoSessao.CORRIDA, TipoSessao.ACADEMIA, TipoSessao.OUTRO_TREINO));

        assertThat(fitness).extracting(Sessao::getTipo).containsExactly(TipoSessao.ACADEMIA, TipoSessao.CORRIDA);
    }

    @Test
    void deveTotalizarPorTipo() {
        salvar(eduardo, null, TipoSessao.CORRIDA, "2026-12-05T09:00:00Z", 30, "5.00");
        salvar(eduardo, null, TipoSessao.CORRIDA, "2026-12-07T09:00:00Z", 45, "7.50");
        salvar(eduardo, null, TipoSessao.CORRIDA, "2026-12-09T09:00:00Z", 20, null);
        salvar(eduardo, null, TipoSessao.ESTUDO, "2026-12-09T20:00:00Z", 90, null);
        salvar(outro, null, TipoSessao.CORRIDA, "2026-12-07T09:00:00Z", 30, "10.00");
        sincronizar();

        List<TotalPorTipo> totais = adapter.totaisPorTipo(eduardo, INICIO_DEZEMBRO_SP, INICIO_JANEIRO_SP,
                EnumSet.allOf(TipoSessao.class));

        TotalPorTipo corrida = totais.stream().filter(t -> t.tipo() == TipoSessao.CORRIDA).findFirst().orElseThrow();
        TotalPorTipo estudo = totais.stream().filter(t -> t.tipo() == TipoSessao.ESTUDO).findFirst().orElseThrow();

        assertThat(totais).hasSize(2);
        assertThat(corrida.quantidade()).isEqualTo(3);
        assertThat(corrida.segundos()).isEqualTo(95 * 60);
        assertThat(corrida.distanciaKm()).isEqualByComparingTo("12.50");
        assertThat(estudo.segundos()).isEqualTo(90 * 60);
        assertThat(estudo.distanciaKm()).isNull();
    }

    @Test
    void excluirOCompromissoDeveManterASessaoSemVinculo() {
        Compromisso compromisso = compromissoAdapter.salvar(Compromisso.novo(eduardo, "Corrida", Categoria.FITNESS,
                DiasDaSemana.todos(), null, false, AGORA));
        Sessao sessao = salvar(eduardo, compromisso.getId(), TipoSessao.CORRIDA, "2026-12-10T09:00:00Z", 30, null);
        sincronizar();

        compromissoAdapter.excluir(compromissoAdapter.buscarPorId(compromisso.getId()).orElseThrow());
        sincronizar();

        Sessao lida = adapter.buscarPorId(sessao.getId()).orElseThrow();
        assertThat(lida.getCompromissoId()).isNull();
    }

    @Test
    void naoDevePermitirTipoInvalidoNoBanco() {
        entityManager.flush();

        assertThatThrownBy(() -> entityManager.createNativeQuery("""
                        insert into sessao (id, usuario_id, tipo, inicio, fim, duracao_segundos)
                        values (gen_random_uuid(), :usuario, 'NATACAO', now() - interval '1 hour', now(), 3600)
                        """)
                .setParameter("usuario", eduardo)
                .executeUpdate())
                .isInstanceOf(Exception.class);
    }

    @Test
    void deveExcluir() {
        Sessao sessao = salvar(eduardo, null, TipoSessao.ESTUDO, "2026-12-10T20:00:00Z", 60, null);
        sincronizar();

        adapter.excluir(adapter.buscarPorId(sessao.getId()).orElseThrow());
        sincronizar();

        assertThat(repository.count()).isZero();
    }
}
