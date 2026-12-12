package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.AlterarStatusRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDetalhe;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
public class AlterarStatusRefeicaoService implements AlterarStatusRefeicaoUseCase {

    private final RefeicaoRepositoryPort refeicaoRepository;

    public AlterarStatusRefeicaoService(RefeicaoRepositoryPort refeicaoRepository) {
        this.refeicaoRepository = refeicaoRepository;
    }

    @Override
    public RefeicaoDetalhe executar(UUID usuarioId, UUID refeicaoId, boolean ativa) {
        Refeicao refeicao = RefeicaoDoUsuario.buscar(refeicaoRepository, usuarioId, refeicaoId);

        if (ativa) {
            refeicao.ativar();
        } else {
            refeicao.desativar();
        }

        return RefeicaoDetalhe.de(refeicaoRepository.salvar(refeicao));
    }
}
