package br.com.ciudadlab.hub.modules.anotacao.application.service;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AnotacaoDetalhe;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.ListarAnotacoesUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.StatusAnotacao;
import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListarAnotacoesService implements ListarAnotacoesUseCase {

    private final AnotacaoRepositoryPort anotacaoRepository;

    public ListarAnotacoesService(AnotacaoRepositoryPort anotacaoRepository) {
        this.anotacaoRepository = anotacaoRepository;
    }

    @Override
    public List<AnotacaoDetalhe> executar(UUID usuarioId, StatusAnotacao status) {
        List<Anotacao> anotacoes = status == StatusAnotacao.CONCLUIDAS
                ? anotacaoRepository.listarConcluidas(usuarioId)
                : anotacaoRepository.listarAbertas(usuarioId);
        return anotacoes.stream().map(AnotacaoDetalhe::de).toList();
    }
}
