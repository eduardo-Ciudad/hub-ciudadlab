package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ConsultarSaldoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.SaldoAtual;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class ConsultarSaldoService implements ConsultarSaldoUseCase {

    private final TransacaoRepositoryPort transacaoRepository;

    public ConsultarSaldoService(TransacaoRepositoryPort transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    @Override
    public SaldoAtual executar(UUID usuarioId) {
        return new SaldoAtual(transacaoRepository.somarTudo(usuarioId).saldo());
    }
}
