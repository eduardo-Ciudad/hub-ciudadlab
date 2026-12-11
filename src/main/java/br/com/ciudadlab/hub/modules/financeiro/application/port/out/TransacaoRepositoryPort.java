package br.com.ciudadlab.hub.modules.financeiro.application.port.out;

import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransacaoRepositoryPort {

    Transacao salvar(Transacao transacao);

    Optional<Transacao> buscarPorId(UUID id);

    void excluir(Transacao transacao);

    List<Transacao> listarPorPeriodo(UUID usuarioId, LocalDate inicio, LocalDate fim);

    TotaisFinanceiros somarPorPeriodo(UUID usuarioId, LocalDate inicio, LocalDate fim);

    TotaisFinanceiros somarTudo(UUID usuarioId);
}
