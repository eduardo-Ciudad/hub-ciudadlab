package br.com.ciudadlab.hub.modules.financeiro.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioJpaRepository;
import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TotaisFinanceiros;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, TransacaoPersistenceAdapter.class})
class TransacaoPersistenceAdapterIntegrationTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 31);
    private static final Instant AGORA = Instant.parse("2026-12-31T12:00:00Z");

    @Autowired
    private TransacaoPersistenceAdapter adapter;

    @Autowired
    private TransacaoJpaRepository repository;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private UsuarioJpaRepository usuarioRepository;

    private UUID eduardo;
    private UUID outro;

    @BeforeEach
    void setUp() {
        eduardo = usuarioAdapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA)).getId();
        outro = usuarioAdapter.salvar(Usuario.novo("Outro", new Email("outro@email.com"), "hash", AGORA)).getId();
        usuarioRepository.flush();
    }

    private Transacao salvar(UUID usuarioId, TipoTransacao tipo, String valor, String descricao, LocalDate data) {
        return adapter.salvar(Transacao.nova(usuarioId, tipo, new BigDecimal(valor), descricao, data, HOJE, AGORA));
    }

    @Test
    void deveSalvarEBuscarPorId() {
        Transacao salva = salvar(eduardo, TipoTransacao.SAIDA, "42.90", "Mercado", LocalDate.of(2026, 12, 10));
        repository.flush();

        Transacao encontrada = adapter.buscarPorId(salva.getId()).orElseThrow();

        assertThat(encontrada.getUsuarioId()).isEqualTo(eduardo);
        assertThat(encontrada.getTipo()).isEqualTo(TipoTransacao.SAIDA);
        assertThat(encontrada.getValor()).isEqualByComparingTo("42.90");
        assertThat(encontrada.getDescricao()).isEqualTo("Mercado");
        assertThat(encontrada.getData()).isEqualTo(LocalDate.of(2026, 12, 10));
    }

    @Test
    void deveListarSomenteOPeriodoEDoUsuarioOrdenadoDoMaisRecente() {
        salvar(eduardo, TipoTransacao.SAIDA, "10", "Novembro", LocalDate.of(2026, 11, 30));
        salvar(eduardo, TipoTransacao.SAIDA, "20", "Inicio de dezembro", LocalDate.of(2026, 12, 1));
        salvar(eduardo, TipoTransacao.ENTRADA, "30", "Fim de dezembro", LocalDate.of(2026, 12, 31));
        salvar(outro, TipoTransacao.SAIDA, "40", "Do outro usuario", LocalDate.of(2026, 12, 15));
        repository.flush();

        List<Transacao> resultado = adapter.listarPorPeriodo(eduardo, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertThat(resultado).extracting(Transacao::getDescricao)
                .containsExactly("Fim de dezembro", "Inicio de dezembro");
    }

    @Test
    void deveSomarEntradasESaidasDoPeriodo() {
        salvar(eduardo, TipoTransacao.ENTRADA, "1000.00", "Salário", LocalDate.of(2026, 12, 5));
        salvar(eduardo, TipoTransacao.ENTRADA, "250.50", "Freela", LocalDate.of(2026, 12, 10));
        salvar(eduardo, TipoTransacao.SAIDA, "300.25", "Aluguel", LocalDate.of(2026, 12, 15));
        salvar(eduardo, TipoTransacao.SAIDA, "999.99", "Fora do periodo", LocalDate.of(2026, 11, 20));
        salvar(outro, TipoTransacao.ENTRADA, "5000.00", "Do outro usuario", LocalDate.of(2026, 12, 10));
        repository.flush();

        TotaisFinanceiros totais = adapter.somarPorPeriodo(eduardo, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertThat(totais.entradas()).isEqualByComparingTo("1250.50");
        assertThat(totais.saidas()).isEqualByComparingTo("300.25");
        assertThat(totais.saldo()).isEqualByComparingTo("950.25");
        assertThat(totais.quantidade()).isEqualTo(3);
    }

    @Test
    void periodoSemTransacoesDeveRetornarZeros() {
        TotaisFinanceiros totais = adapter.somarPorPeriodo(eduardo, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertThat(totais.entradas()).isEqualByComparingTo("0");
        assertThat(totais.saidas()).isEqualByComparingTo("0");
        assertThat(totais.quantidade()).isZero();
    }

    @Test
    void periodoSoComSaidasDeveTerEntradasZeradas() {
        salvar(eduardo, TipoTransacao.SAIDA, "80.00", "Farmácia", LocalDate.of(2026, 12, 3));
        repository.flush();

        TotaisFinanceiros totais = adapter.somarPorPeriodo(eduardo, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertThat(totais.entradas()).isEqualByComparingTo("0");
        assertThat(totais.saidas()).isEqualByComparingTo("80.00");
        assertThat(totais.saldo()).isEqualByComparingTo("-80.00");
    }

    @Test
    void somarTudoDeveConsiderarTodosOsMesesDoUsuario() {
        salvar(eduardo, TipoTransacao.ENTRADA, "500.00", "Janeiro", LocalDate.of(2026, 1, 10));
        salvar(eduardo, TipoTransacao.SAIDA, "120.00", "Dezembro", LocalDate.of(2026, 12, 10));
        salvar(outro, TipoTransacao.SAIDA, "1000.00", "Do outro usuario", LocalDate.of(2026, 6, 10));
        repository.flush();

        TotaisFinanceiros totais = adapter.somarTudo(eduardo);

        assertThat(totais.saldo()).isEqualByComparingTo("380.00");
        assertThat(totais.quantidade()).isEqualTo(2);
    }

    @Test
    void deveExcluir() {
        Transacao salva = salvar(eduardo, TipoTransacao.SAIDA, "15.00", "Café", LocalDate.of(2026, 12, 2));
        repository.flush();

        adapter.excluir(salva);
        repository.flush();

        assertThat(adapter.buscarPorId(salva.getId())).isEmpty();
    }

    @Test
    void edicaoDeveAtualizarSemDuplicar() {
        Transacao salva = salvar(eduardo, TipoTransacao.SAIDA, "15.00", "Café", LocalDate.of(2026, 12, 2));
        repository.flush();

        salva.editar(TipoTransacao.SAIDA, new BigDecimal("18.00"), "Café com pão", LocalDate.of(2026, 12, 2), HOJE);
        adapter.salvar(salva);
        repository.flush();

        assertThat(repository.count()).isEqualTo(1);
        assertThat(adapter.buscarPorId(salva.getId()).orElseThrow().getValor()).isEqualByComparingTo("18.00");
    }
}
