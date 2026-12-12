package br.com.ciudadlab.hub.modules.refeicao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.RegistroRefeicao;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, RefeicaoPersistenceAdapter.class,
        RegistroRefeicaoPersistenceAdapter.class})
class RefeicaoPersistenceIntegrationTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T15:00:00Z");
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);

    @Autowired
    private RefeicaoPersistenceAdapter refeicaoAdapter;

    @Autowired
    private RegistroRefeicaoPersistenceAdapter registroAdapter;

    @Autowired
    private RefeicaoJpaRepository refeicaoRepository;

    @Autowired
    private RegistroRefeicaoJpaRepository registroRepository;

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

    private Refeicao salvar(UUID usuarioId, String nome, LocalTime horario) {
        return refeicaoAdapter.salvar(Refeicao.nova(usuarioId, nome, horario, AGORA));
    }

    @Test
    void deveListarPorHorarioComSemHorarioNoFimEIsolarUsuarios() {
        salvar(eduardo, "Lanche", null);
        salvar(eduardo, "Jantar", LocalTime.of(20, 0));
        salvar(eduardo, "Café", LocalTime.of(7, 0));
        salvar(outro, "Do outro", LocalTime.of(6, 0));
        sincronizar();

        assertThat(refeicaoAdapter.listarPorUsuario(eduardo)).extracting(Refeicao::getNome)
                .containsExactly("Café", "Jantar", "Lanche");
    }

    @Test
    void listarAtivasDeveIgnorarDesativadas() {
        salvar(eduardo, "Café", LocalTime.of(7, 0));
        Refeicao ceia = salvar(eduardo, "Ceia", LocalTime.of(23, 0));
        ceia.desativar();
        refeicaoAdapter.salvar(ceia);
        sincronizar();

        assertThat(refeicaoAdapter.listarAtivasPorUsuario(eduardo)).extracting(Refeicao::getNome).containsExactly("Café");
    }

    @Test
    void existeComNomeDeveIgnorarMaiusculasEOutrosUsuarios() {
        Refeicao almoco = salvar(eduardo, "Almoço", null);
        salvar(outro, "Jantar", null);
        sincronizar();

        assertThat(refeicaoAdapter.existeComNome(eduardo, "ALMOÇO")).isTrue();
        assertThat(refeicaoAdapter.existeComNome(eduardo, "Jantar")).isFalse();
        assertThat(refeicaoAdapter.existeComNomeEmOutra(eduardo, "almoço", almoco.getId())).isFalse();
        assertThat(refeicaoAdapter.existeComNomeEmOutra(eduardo, "almoço", UUID.randomUUID())).isTrue();
    }

    @Test
    void indiceUnicoDeveBarrarNomeRepetidoComOutrasMaiusculas() {
        salvar(eduardo, "Almoço", null);
        refeicaoRepository.flush();

        salvar(eduardo, "ALMOÇO", null);

        assertThatThrownBy(() -> refeicaoRepository.flush()).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void mesmoNomeEmUsuariosDiferentesDevePassar() {
        salvar(eduardo, "Almoço", null);
        salvar(outro, "Almoço", null);

        refeicaoRepository.flush();

        assertThat(refeicaoRepository.count()).isEqualTo(2);
    }

    @Test
    void naoDevePermitirDoisRegistrosNoMesmoDia() {
        Refeicao cafe = salvar(eduardo, "Café", null);
        registroAdapter.salvar(RegistroRefeicao.registrar(cafe, SEXTA, SEXTA, AGORA));
        registroRepository.flush();

        registroAdapter.salvar(RegistroRefeicao.registrar(cafe, SEXTA, SEXTA, AGORA));

        assertThatThrownBy(() -> registroRepository.flush()).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveRetornarSomenteAsRegistradasNoDia() {
        Refeicao cafe = salvar(eduardo, "Café", null);
        Refeicao almoco = salvar(eduardo, "Almoço", null);
        registroAdapter.salvar(RegistroRefeicao.registrar(cafe, SEXTA, SEXTA, AGORA));
        registroAdapter.salvar(RegistroRefeicao.registrar(almoco, SEXTA.minusDays(1), SEXTA, AGORA));
        sincronizar();

        assertThat(registroAdapter.refeicoesRegistradasEm(List.of(cafe.getId(), almoco.getId()), SEXTA))
                .containsExactly(cafe.getId());
        assertThat(registroAdapter.buscar(cafe.getId(), SEXTA)).isPresent();
        assertThat(registroAdapter.refeicoesRegistradasEm(List.of(), SEXTA)).isEmpty();
    }

    @Test
    void excluirRefeicaoDeveApagarOHistorico() {
        Refeicao cafe = salvar(eduardo, "Café", null);
        registroAdapter.salvar(RegistroRefeicao.registrar(cafe, SEXTA, SEXTA, AGORA));
        sincronizar();

        refeicaoAdapter.excluir(refeicaoAdapter.buscarPorId(cafe.getId()).orElseThrow());
        sincronizar();

        assertThat(registroRepository.count()).isZero();
    }
}
