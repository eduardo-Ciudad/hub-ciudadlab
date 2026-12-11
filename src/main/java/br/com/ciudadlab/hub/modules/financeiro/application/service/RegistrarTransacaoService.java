package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.RegistrarTransacaoComando;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.RegistrarTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.TransacaoDetalhe;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class RegistrarTransacaoService implements RegistrarTransacaoUseCase {

    private final TransacaoRepositoryPort transacaoRepository;
    private final Clock clock;

    public RegistrarTransacaoService(TransacaoRepositoryPort transacaoRepository, Clock clock) {
        this.transacaoRepository = transacaoRepository;
        this.clock = clock;
    }

    @Override
    public TransacaoDetalhe executar(RegistrarTransacaoComando comando) {
        Transacao transacao = Transacao.nova(comando.usuarioId(), comando.tipo(), comando.valor(), comando.descricao(),
                comando.data(), DataDeReferencia.hoje(clock), clock.instant());

        return TransacaoDetalhe.de(transacaoRepository.salvar(transacao));
    }
}
