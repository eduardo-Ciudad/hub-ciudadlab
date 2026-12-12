package br.com.ciudadlab.hub.modules.feed.adapter.out.modulos;

import br.com.ciudadlab.hub.modules.auth.application.port.in.BuscarPerfilUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.PerfilUsuario;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDoDia;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissosDoDiaUseCase;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.SessaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.domain.model.TipoAtividade;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ConsultarSaldoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensal;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensalUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.SaldoAtual;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDoDia;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicoesDoDiaUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ListarSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FontesDoFeedAdapterTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);

    @Mock
    private BuscarPerfilUseCase buscarPerfil;

    @Mock
    private CompromissosDoDiaUseCase compromissosDoDia;

    @Mock
    private RefeicoesDoDiaUseCase refeicoesDoDia;

    @Mock
    private ListarSessoesUseCase listarSessoes;

    @Mock
    private ConsultarSaldoUseCase consultarSaldo;

    @Mock
    private ResumoMensalUseCase resumoMensal;

    @Nested
    class Perfil {

        @Test
        void deveRetornarONome() {
            when(buscarPerfil.executar(USUARIO_ID)).thenReturn(new PerfilUsuario(USUARIO_ID, "Eduardo", "e@email.com"));

            assertThat(new PerfilFonteAdapter(buscarPerfil).nomeDo(USUARIO_ID)).isEqualTo("Eduardo");
        }
    }

    @Nested
    class Compromissos {

        @Test
        void deveConverterOsCompromissosDoDia() {
            UUID id = UUID.randomUUID();
            when(compromissosDoDia.executar(USUARIO_ID, SEXTA)).thenReturn(List.of(
                    new CompromissoDoDia(id, "Corrida", Categoria.FITNESS, LocalTime.of(6, 30), true)));

            List<CompromissoDoFeed> resultado = new CompromissosFonteAdapter(compromissosDoDia).doDia(USUARIO_ID, SEXTA);

            assertThat(resultado).containsExactly(new CompromissoDoFeed(id, "Corrida", "FITNESS", LocalTime.of(6, 30), true));
        }
    }

    @Nested
    class Refeicoes {

        @Test
        void deveConverterAsRefeicoesDoDia() {
            UUID id = UUID.randomUUID();
            when(refeicoesDoDia.executar(USUARIO_ID, SEXTA)).thenReturn(List.of(
                    new RefeicaoDoDia(id, "Café", LocalTime.of(7, 0), true)));

            List<RefeicaoDoFeed> resultado = new RefeicoesFonteAdapter(refeicoesDoDia).doDia(USUARIO_ID, SEXTA);

            assertThat(resultado).containsExactly(new RefeicaoDoFeed(id, "Café", LocalTime.of(7, 0), true));
        }
    }

    @Nested
    class Sessoes {

        private SessaoDetalhe sessao(TipoSessao tipo, String inicio, int duracao) {
            Instant comeco = Instant.parse(inicio);
            return new SessaoDetalhe(UUID.randomUUID(), null, tipo, tipo.modulo(), null, comeco,
                    comeco.plusSeconds(duracao), duracao, null, null);
        }

        @Test
        void deveFiltrarAsSessoesDoDiaNoFusoDeSaoPaulo() {
            when(listarSessoes.executar(USUARIO_ID, YearMonth.of(2026, 12), null)).thenReturn(List.of(
                    sessao(TipoSessao.CORRIDA, "2026-12-11T09:00:00Z", 2400),
                    sessao(TipoSessao.ESTUDO, "2026-12-12T02:30:00Z", 1800),
                    sessao(TipoSessao.ESTUDO, "2026-12-11T02:30:00Z", 3600),
                    sessao(TipoSessao.ACADEMIA, "2026-12-12T03:30:00Z", 3600)));

            List<SessaoDoFeed> resultado = new SessoesFonteAdapter(listarSessoes).doDia(USUARIO_ID, SEXTA);

            assertThat(resultado).containsExactly(
                    new SessaoDoFeed(TipoAtividade.FITNESS, 2400),
                    new SessaoDoFeed(TipoAtividade.ESTUDO, 1800));
        }

        @Test
        void moduloDeveVirarOTipoDeAtividade() {
            when(listarSessoes.executar(USUARIO_ID, YearMonth.of(2026, 12), null)).thenReturn(List.of(
                    sessao(TipoSessao.OUTRO_TREINO, "2026-12-11T15:00:00Z", 600)));

            assertThat(new SessoesFonteAdapter(listarSessoes).doDia(USUARIO_ID, SEXTA))
                    .extracting(SessaoDoFeed::tipo).containsExactly(TipoAtividade.FITNESS);
            assertThat(Modulo.FITNESS).isEqualTo(TipoSessao.OUTRO_TREINO.modulo());
        }
    }

    @Nested
    class Financeiro {

        @Test
        void deveJuntarSaldoTotalComOMes() {
            YearMonth dezembro = YearMonth.of(2026, 12);
            when(consultarSaldo.executar(USUARIO_ID)).thenReturn(new SaldoAtual(new BigDecimal("950.25")));
            when(resumoMensal.executar(USUARIO_ID, dezembro)).thenReturn(new ResumoMensal(dezembro,
                    new BigDecimal("1250.50"), new BigDecimal("300.25"), new BigDecimal("950.25"), 3));

            FinanceiroDoFeed resultado = new FinanceiroFonteAdapter(consultarSaldo, resumoMensal).resumo(USUARIO_ID, dezembro);

            assertThat(resultado).isEqualTo(new FinanceiroDoFeed(new BigDecimal("950.25"), new BigDecimal("1250.50"),
                    new BigDecimal("300.25")));
        }
    }
}
