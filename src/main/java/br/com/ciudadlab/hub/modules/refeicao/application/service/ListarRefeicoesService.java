package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.ListarRefeicoesUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDetalhe;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListarRefeicoesService implements ListarRefeicoesUseCase {

    private final RefeicaoRepositoryPort refeicaoRepository;

    public ListarRefeicoesService(RefeicaoRepositoryPort refeicaoRepository) {
        this.refeicaoRepository = refeicaoRepository;
    }

    @Override
    public List<RefeicaoDetalhe> executar(UUID usuarioId) {
        return refeicaoRepository.listarPorUsuario(usuarioId).stream().map(RefeicaoDetalhe::de).toList();
    }
}
