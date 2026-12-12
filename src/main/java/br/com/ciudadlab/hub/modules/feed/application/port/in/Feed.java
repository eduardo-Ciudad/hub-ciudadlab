package br.com.ciudadlab.hub.modules.feed.application.port.in;

import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.domain.model.Progresso;
import br.com.ciudadlab.hub.modules.feed.domain.model.Saudacao;

import java.time.LocalDate;
import java.util.List;

public record Feed(Saudacao saudacao, String nome, LocalDate data, Progresso progresso,
                   List<CompromissoDoFeed> compromissos, List<RefeicaoDoFeed> refeicoes, AtividadeDoDia atividadeDoDia,
                   FinanceiroDoFeed financeiro) {
}
