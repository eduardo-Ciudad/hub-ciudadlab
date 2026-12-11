package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ListarTransacoesUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.TransacaoDetalhe;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListarTransacoesService implements ListarTransacoesUseCase {

    private final TransacaoRepositoryPort transacaoRepository;
    private final Clock clock;

    public ListarTransacoesService(TransacaoRepositoryPort transacaoRepository, Clock clock) {
        this.transacaoRepository = transacaoRepository;
        this.clock = clock;
    }

    @Override
    public List<TransacaoDetalhe> executar(UUID usuarioId, YearMonth mes) {
        YearMonth referencia = DataDeReferencia.mesOuAtual(mes, clock);

        return transacaoRepository.listarPorPeriodo(usuarioId, referencia.atDay(1), referencia.atEndOfMonth())
                .stream()
                .map(TransacaoDetalhe::de)
                .toList();
    }
}
