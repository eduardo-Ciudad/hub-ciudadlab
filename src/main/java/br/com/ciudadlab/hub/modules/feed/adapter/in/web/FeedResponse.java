package br.com.ciudadlab.hub.modules.feed.adapter.in.web;

import br.com.ciudadlab.hub.modules.feed.application.port.in.Feed;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record FeedResponse(String saudacao, String nome, LocalDate data, DayOfWeek diaDaSemana, ProgressoResponse progresso,
                           List<CompromissoResponse> compromissos, List<RefeicaoResponse> refeicoes,
                           AtividadeResponse atividadeDoDia, FinanceiroResponse financeiro) {

    public record ProgressoResponse(int concluidos, int total) {
    }

    public record CompromissoResponse(UUID id, String titulo, String categoria,
                                      @JsonFormat(pattern = "HH:mm") LocalTime horario, boolean concluido) {
    }

    public record RefeicaoResponse(UUID id, String nome, @JsonFormat(pattern = "HH:mm") LocalTime horario, boolean comeu) {
    }

    public record AtividadeResponse(int sessoes, long minutosFitness, long minutosEstudo) {
    }

    public record FinanceiroResponse(BigDecimal saldo, BigDecimal entradasDoMes, BigDecimal saidasDoMes) {
    }

    static FeedResponse de(Feed feed) {
        return new FeedResponse(
                feed.saudacao().texto(),
                feed.nome(),
                feed.data(),
                feed.data().getDayOfWeek(),
                new ProgressoResponse(feed.progresso().concluidos(), feed.progresso().total()),
                feed.compromissos().stream()
                        .map(c -> new CompromissoResponse(c.id(), c.titulo(), c.categoria(), c.horario(), c.concluido()))
                        .toList(),
                feed.refeicoes().stream()
                        .map(r -> new RefeicaoResponse(r.id(), r.nome(), r.horario(), r.comeu()))
                        .toList(),
                new AtividadeResponse(feed.atividadeDoDia().sessoes(), feed.atividadeDoDia().minutosFitness(),
                        feed.atividadeDoDia().minutosEstudo()),
                new FinanceiroResponse(feed.financeiro().saldo(), feed.financeiro().entradasDoMes(),
                        feed.financeiro().saidasDoMes()));
    }
}
