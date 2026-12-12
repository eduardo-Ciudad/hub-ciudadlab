package br.com.ciudadlab.hub.modules.feed.application.service;

import br.com.ciudadlab.hub.modules.feed.application.port.in.AtividadeDoDia;
import br.com.ciudadlab.hub.modules.feed.application.port.in.Feed;
import br.com.ciudadlab.hub.modules.feed.application.port.in.MontarFeedUseCase;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissosFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.PerfilFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicoesFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.SessaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.SessoesFonte;
import br.com.ciudadlab.hub.modules.feed.domain.model.Progresso;
import br.com.ciudadlab.hub.modules.feed.domain.model.Saudacao;
import br.com.ciudadlab.hub.modules.feed.domain.model.TipoAtividade;
import br.com.ciudadlab.hub.shared.time.Fuso;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class MontarFeedService implements MontarFeedUseCase {

    private final PerfilFonte perfil;
    private final CompromissosFonte compromissos;
    private final RefeicoesFonte refeicoes;
    private final SessoesFonte sessoes;
    private final FinanceiroFonte financeiro;
    private final Clock clock;

    public MontarFeedService(PerfilFonte perfil,
                             CompromissosFonte compromissos,
                             RefeicoesFonte refeicoes,
                             SessoesFonte sessoes,
                             FinanceiroFonte financeiro,
                             Clock clock) {
        this.perfil = perfil;
        this.compromissos = compromissos;
        this.refeicoes = refeicoes;
        this.sessoes = sessoes;
        this.financeiro = financeiro;
        this.clock = clock;
    }

    @Override
    public Feed executar(UUID usuarioId, LocalDate data) {
        ZonedDateTime agora = ZonedDateTime.now(clock.withZone(Fuso.SAO_PAULO));
        LocalDate dia = data != null ? data : agora.toLocalDate();

        List<CompromissoDoFeed> compromissosDoDia = compromissos.doDia(usuarioId, dia);
        List<RefeicaoDoFeed> refeicoesDoDia = refeicoes.doDia(usuarioId, dia);

        Progresso progresso = Progresso.somar(
                new Progresso((int) compromissosDoDia.stream().filter(CompromissoDoFeed::concluido).count(),
                        compromissosDoDia.size()),
                new Progresso((int) refeicoesDoDia.stream().filter(RefeicaoDoFeed::comeu).count(),
                        refeicoesDoDia.size()));

        return new Feed(Saudacao.para(agora.toLocalTime()), perfil.nomeDo(usuarioId), dia, progresso, compromissosDoDia,
                refeicoesDoDia, atividade(sessoes.doDia(usuarioId, dia)), financeiro.resumo(usuarioId, YearMonth.from(dia)));
    }

    private AtividadeDoDia atividade(List<SessaoDoFeed> sessoesDoDia) {
        long segundosFitness = segundosDe(sessoesDoDia, TipoAtividade.FITNESS);
        long segundosEstudo = segundosDe(sessoesDoDia, TipoAtividade.ESTUDO);
        return new AtividadeDoDia(sessoesDoDia.size(), segundosFitness / 60, segundosEstudo / 60);
    }

    private long segundosDe(List<SessaoDoFeed> sessoesDoDia, TipoAtividade tipo) {
        return sessoesDoDia.stream().filter(sessao -> sessao.tipo() == tipo).mapToLong(SessaoDoFeed::duracaoSegundos).sum();
    }
}
