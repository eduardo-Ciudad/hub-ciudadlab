package br.com.ciudadlab.hub.modules.anotacao.application.service;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AlterarConclusaoAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AnotacaoDetalhe;
import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Transactional
public class AlterarConclusaoAnotacaoService implements AlterarConclusaoAnotacaoUseCase {

    private final AnotacaoRepositoryPort anotacaoRepository;
    private final Clock clock;

    public AlterarConclusaoAnotacaoService(AnotacaoRepositoryPort anotacaoRepository, Clock clock) {
        this.anotacaoRepository = anotacaoRepository;
        this.clock = clock;
    }

    @Override
    public AnotacaoDetalhe executar(UUID usuarioId, UUID anotacaoId, boolean concluida) {
        Anotacao anotacao = AnotacaoDoUsuario.buscar(anotacaoRepository, usuarioId, anotacaoId);
        if (concluida) {
            anotacao.concluir(clock.instant());
        } else {
            anotacao.reabrir(clock.instant());
        }
        return AnotacaoDetalhe.de(anotacaoRepository.salvar(anotacao));
    }
}
