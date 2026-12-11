package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ExcluirTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.TransacaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
public class ExcluirTransacaoService implements ExcluirTransacaoUseCase {

    private final TransacaoRepositoryPort transacaoRepository;

    public ExcluirTransacaoService(TransacaoRepositoryPort transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    @Override
    public void executar(UUID usuarioId, UUID transacaoId) {
        Transacao transacao = transacaoRepository.buscarPorId(transacaoId)
                .filter(encontrada -> encontrada.pertenceA(usuarioId))
                .orElseThrow(TransacaoNaoEncontradaException::new);

        transacaoRepository.excluir(transacao);
    }
}
