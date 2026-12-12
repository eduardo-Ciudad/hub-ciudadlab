package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.ExcluirRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
public class ExcluirRefeicaoService implements ExcluirRefeicaoUseCase {

    private final RefeicaoRepositoryPort refeicaoRepository;

    public ExcluirRefeicaoService(RefeicaoRepositoryPort refeicaoRepository) {
        this.refeicaoRepository = refeicaoRepository;
    }

    @Override
    public void executar(UUID usuarioId, UUID refeicaoId) {
        refeicaoRepository.excluir(RefeicaoDoUsuario.buscar(refeicaoRepository, usuarioId, refeicaoId));
    }
}
