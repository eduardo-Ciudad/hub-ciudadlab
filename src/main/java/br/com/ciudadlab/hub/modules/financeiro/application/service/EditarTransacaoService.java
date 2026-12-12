package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.EditarTransacaoComando;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.EditarTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.TransacaoDetalhe;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.TransacaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class EditarTransacaoService implements EditarTransacaoUseCase {

    private final TransacaoRepositoryPort transacaoRepository;
    private final Clock clock;

    public EditarTransacaoService(TransacaoRepositoryPort transacaoRepository, Clock clock) {
        this.transacaoRepository = transacaoRepository;
        this.clock = clock;
    }

    @Override
    public TransacaoDetalhe executar(EditarTransacaoComando comando) {
        Transacao transacao = transacaoRepository.buscarPorId(comando.transacaoId())
                .filter(encontrada -> encontrada.pertenceA(comando.usuarioId()))
                .orElseThrow(TransacaoNaoEncontradaException::new);

        transacao.editar(comando.tipo(), comando.valor(), comando.descricao(), comando.data(),
                DataDeReferencia.hoje(clock));

        return TransacaoDetalhe.de(transacaoRepository.salvar(transacao));
    }
}
