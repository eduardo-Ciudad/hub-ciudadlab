package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.ExcluirSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
public class ExcluirSessaoService implements ExcluirSessaoUseCase {

    private final SessaoRepositoryPort sessaoRepository;

    public ExcluirSessaoService(SessaoRepositoryPort sessaoRepository) {
        this.sessaoRepository = sessaoRepository;
    }

    @Override
    public void executar(UUID usuarioId, UUID sessaoId) {
        sessaoRepository.excluir(SessaoDoUsuario.buscar(sessaoRepository, usuarioId, sessaoId));
    }
}
