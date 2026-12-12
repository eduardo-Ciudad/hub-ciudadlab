package br.com.ciudadlab.hub.modules.feed.application.service;

import br.com.ciudadlab.hub.modules.feed.application.port.in.Feed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissosFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.PerfilFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicoesFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.SessaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.SessoesFonte;
import br.com.ciudadlab.hub.modules.feed.domain.model.Progresso;
import br.com.ciudadlab.hub.modules.feed.domain.model.Saudacao;
import br.com.ciudadlab.hub.modules.feed.domain.model.TipoAtividade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MontarFeedServiceTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);
    private static final FinanceiroDoFeed FINANCEIRO = new FinanceiroDoFeed(new BigDecimal("950.25"),
            new BigDecimal("1250.50"), new BigDecimal("300.25"));

    @Mock
    private PerfilFonte perfil;

    @Mock
    private CompromissosFonte compromissos;

    @Mock
    private RefeicoesFonte refeicoes;

    @Mock
    private SessoesFonte sessoes;

    @Mock
    private FinanceiroFonte financeiro;

    private MontarFeedService serviceEm(String instante) {
        return new MontarFeedService(perfil, compromissos, refeicoes, sessoes, financeiro,
                Clock.fixed(Instant.parse(instante), ZoneOffset.UTC));
    }

    private void fontesDoDia(LocalDate dia, List<CompromissoDoFeed> doDia, List<RefeicaoDoFeed> refeicoesDoDia,
                             List<SessaoDoFeed> sessoesDoDia) {
        when(perfil.nomeDo(USUARIO_ID)).thenReturn("Eduardo");
        when(compromissos.doDia(USUARIO_ID, dia)).thenReturn(doDia);
        when(refeicoes.doDia(USUARIO_ID, dia)).thenReturn(refeicoesDoDia);
        when(sessoes.doDia(USUARIO_ID, dia)).thenReturn(sessoesDoDia);
        when(financeiro.resumo(USUARIO_ID, YearMonth.from(dia))).thenReturn(FINANCEIRO);
    }

    @Test
    void deveMontarOFeedCompletoDoDia() {
        fontesDoDia(SEXTA,
                List.of(new CompromissoDoFeed(UUID.randomUUID(), "Corrida", "FITNESS", LocalTime.of(6, 30), true),
                        new CompromissoDoFeed(UUID.randomUUID(), "Estudo", "ESTUDO", LocalTime.of(20, 0), false),
                        new CompromissoDoFeed(UUID.randomUUID(), "AWS Builder Center", "LEMBRETE", LocalTime.of(8, 0), true)),
                List.of(new RefeicaoDoFeed(UUID.randomUUID(), "Café", LocalTime.of(7, 0), true),
                        new RefeicaoDoFeed(UUID.randomUUID(), "Almoço", LocalTime.of(12, 0), false)),
                List.of(new SessaoDoFeed(TipoAtividade.FITNESS, 2400),
                        new SessaoDoFeed(TipoAtividade.ESTUDO, 3600),
                        new SessaoDoFeed(TipoAtividade.ESTUDO, 1859)));

        Feed feed = serviceEm("2026-12-11T12:00:00Z").executar(USUARIO_ID, null);

        assertThat(feed.saudacao()).isEqualTo(Saudacao.BOM_DIA);
        assertThat(feed.nome()).isEqualTo("Eduardo");
        assertThat(feed.data()).isEqualTo(SEXTA);
        assertThat(feed.progresso()).isEqualTo(new Progresso(3, 5));
        assertThat(feed.compromissos()).hasSize(3);
        assertThat(feed.refeicoes()).hasSize(2);
        assertThat(feed.atividadeDoDia().sessoes()).isEqualTo(3);
        assertThat(feed.atividadeDoDia().minutosFitness()).isEqualTo(40);
        assertThat(feed.atividadeDoDia().minutosEstudo()).isEqualTo(90);
        assertThat(feed.financeiro()).isEqualTo(FINANCEIRO);
    }

    @Test
    void semDataDeveUsarODiaDeSaoPauloEABoaNoite() {
        fontesDoDia(SEXTA, List.of(), List.of(), List.of());

        Feed feed = serviceEm("2026-12-12T01:30:00Z").executar(USUARIO_ID, null);

        assertThat(feed.data()).isEqualTo(SEXTA);
        assertThat(feed.saudacao()).isEqualTo(Saudacao.BOA_NOITE);
    }

    @Test
    void comDataExplicitaDeveBuscarAqueleDiaEOMesDele() {
        LocalDate diaDeNovembro = LocalDate.of(2026, 11, 20);
        fontesDoDia(diaDeNovembro, List.of(), List.of(), List.of());

        Feed feed = serviceEm("2026-12-11T18:00:00Z").executar(USUARIO_ID, diaDeNovembro);

        assertThat(feed.data()).isEqualTo(diaDeNovembro);
        assertThat(feed.saudacao()).isEqualTo(Saudacao.BOA_TARDE);
    }

    @Test
    void diaVazioDeveTerProgressoZeroEAtividadeZerada() {
        fontesDoDia(SEXTA, List.of(), List.of(), List.of());

        Feed feed = serviceEm("2026-12-11T12:00:00Z").executar(USUARIO_ID, SEXTA);

        assertThat(feed.progresso()).isEqualTo(new Progresso(0, 0));
        assertThat(feed.atividadeDoDia().sessoes()).isZero();
        assertThat(feed.atividadeDoDia().minutosFitness()).isZero();
        assertThat(feed.atividadeDoDia().minutosEstudo()).isZero();
    }
}
