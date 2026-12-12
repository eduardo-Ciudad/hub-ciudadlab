package br.com.ciudadlab.hub.modules.compromisso.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.ConclusaoCompromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.DiasDaSemana;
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
import java.util.Set;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, CompromissoPersistenceAdapter.class,
        ConclusaoPersistenceAdapter.class})
class CompromissoPersistenceIntegrationTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T15:00:00Z");
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);

    @Autowired
    private CompromissoPersistenceAdapter compromissoAdapter;

    @Autowired
    private ConclusaoPersistenceAdapter conclusaoAdapter;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private ConclusaoJpaRepository conclusaoRepository;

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

    private Compromisso salvar(UUID usuarioId, String titulo, DiasDaSemana dias, LocalTime horario) {
        return compromissoAdapter.salvar(Compromisso.novo(usuarioId, titulo, Categoria.FITNESS, dias, horario,
                horario != null, AGORA));
    }

    @Test
    void deveGravarELerDiasDaSemanaEHorario() {
        Compromisso salvo = salvar(eduardo, "Corrida", DiasDaSemana.de(MONDAY, WEDNESDAY, FRIDAY), LocalTime.of(6, 30));
        sincronizar();

        Compromisso lido = compromissoAdapter.buscarPorId(salvo.getId()).orElseThrow();

        assertThat(lido.getDiasDaSemana().dias()).containsExactlyInAnyOrder(MONDAY, WEDNESDAY, FRIDAY);
        assertThat(lido.getHorario()).isEqualTo(LocalTime.of(6, 30));
        assertThat(lido.isNotificar()).isTrue();
        assertThat(lido.isAtivo()).isTrue();
        assertThat(lido.getCategoria()).isEqualTo(Categoria.FITNESS);
    }

    @Test
    void deveGravarOsBitsNaColuna() {
        Compromisso salvo = salvar(eduardo, "Corrida", DiasDaSemana.de(MONDAY, WEDNESDAY, FRIDAY), null);
        sincronizar();

        Number bits = (Number) entityManager
                .createNativeQuery("select dias_semana from compromisso where id = :id")
                .setParameter("id", salvo.getId())
                .getSingleResult();

        assertThat(bits.intValue()).isEqualTo(21);
    }

    @Test
    void deveListarPorHorarioComSemHorarioNoFimEIsolarUsuarios() {
        salvar(eduardo, "Sem horário", DiasDaSemana.todos(), null);
        salvar(eduardo, "Noite", DiasDaSemana.todos(), LocalTime.of(20, 0));
        salvar(eduardo, "Manhã", DiasDaSemana.todos(), LocalTime.of(6, 0));
        salvar(outro, "Do outro", DiasDaSemana.todos(), LocalTime.of(7, 0));
        sincronizar();

        assertThat(compromissoAdapter.listarPorUsuario(eduardo)).extracting(Compromisso::getTitulo)
                .containsExactly("Manhã", "Noite", "Sem horário");
    }

    @Test
    void listarAtivosDeveIgnorarDesativados() {
        salvar(eduardo, "Ativo", DiasDaSemana.todos(), null);
        Compromisso pausado = salvar(eduardo, "Pausado", DiasDaSemana.todos(), null);
        pausado.desativar();
        compromissoAdapter.salvar(pausado);
        sincronizar();

        assertThat(compromissoAdapter.listarAtivosPorUsuario(eduardo)).extracting(Compromisso::getTitulo)
                .containsExactly("Ativo");
    }

    @Test
    void deveSalvarEBuscarConclusao() {
        Compromisso corrida = salvar(eduardo, "Corrida", DiasDaSemana.todos(), null);
        conclusaoAdapter.salvar(ConclusaoCompromisso.registrar(corrida, SEXTA, SEXTA, AGORA));
        sincronizar();

        assertThat(conclusaoAdapter.buscar(corrida.getId(), SEXTA)).isPresent();
        assertThat(conclusaoAdapter.buscar(corrida.getId(), SEXTA.minusDays(1))).isEmpty();
    }

    @Test
    void naoDevePermitirDuasConclusoesNoMesmoDia() {
        Compromisso corrida = salvar(eduardo, "Corrida", DiasDaSemana.todos(), null);
        conclusaoAdapter.salvar(ConclusaoCompromisso.registrar(corrida, SEXTA, SEXTA, AGORA));
        conclusaoRepository.flush();

        conclusaoAdapter.salvar(ConclusaoCompromisso.registrar(corrida, SEXTA, SEXTA, AGORA));

        assertThatThrownBy(() -> conclusaoRepository.flush()).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveRetornarSomenteOsConcluidosNoDia() {
        Compromisso corrida = salvar(eduardo, "Corrida", DiasDaSemana.todos(), null);
        Compromisso estudo = salvar(eduardo, "Estudo", DiasDaSemana.todos(), null);
        conclusaoAdapter.salvar(ConclusaoCompromisso.registrar(corrida, SEXTA, SEXTA, AGORA));
        conclusaoAdapter.salvar(ConclusaoCompromisso.registrar(estudo, SEXTA.minusDays(1), SEXTA, AGORA));
        sincronizar();

        Set<UUID> concluidos = conclusaoAdapter.compromissosConcluidosEm(List.of(corrida.getId(), estudo.getId()), SEXTA);

        assertThat(concluidos).containsExactly(corrida.getId());
        assertThat(conclusaoAdapter.compromissosConcluidosEm(List.of(), SEXTA)).isEmpty();
    }

    @Test
    void excluirCompromissoDeveApagarAsConclusoes() {
        Compromisso corrida = salvar(eduardo, "Corrida", DiasDaSemana.todos(), null);
        conclusaoAdapter.salvar(ConclusaoCompromisso.registrar(corrida, SEXTA, SEXTA, AGORA));
        sincronizar();

        compromissoAdapter.excluir(compromissoAdapter.buscarPorId(corrida.getId()).orElseThrow());
        sincronizar();

        assertThat(compromissoAdapter.buscarPorId(corrida.getId())).isEmpty();
        assertThat(conclusaoAdapter.buscar(corrida.getId(), SEXTA)).isEmpty();
    }

    @Test
    void naoDevePermitirNotificacaoSemHorarioNoBanco() {
        entityManager.flush();

        assertThatThrownBy(() -> entityManager.createNativeQuery("""
                        insert into compromisso (usuario_id, titulo, categoria, dias_semana, notificar)
                        values (:usuario, 'Teste', 'OUTRO', 1, true)
                        """)
                .setParameter("usuario", eduardo)
                .executeUpdate())
                .isInstanceOf(Exception.class);
    }
}
