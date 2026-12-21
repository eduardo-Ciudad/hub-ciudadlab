package br.com.ciudadlab.hub.modules.anotacao.application.service;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.ExcluirAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
public class ExcluirAnotacaoService implements ExcluirAnotacaoUseCase {

    private final AnotacaoRepositoryPort anotacaoRepository;

    public ExcluirAnotacaoService(AnotacaoRepositoryPort anotacaoRepository) {
        this.anotacaoRepository = anotacaoRepository;
    }

    @Override
    public void executar(UUID usuarioId, UUID anotacaoId) {
        anotacaoRepository.excluir(AnotacaoDoUsuario.buscar(anotacaoRepository, usuarioId, anotacaoId));
    }
}
