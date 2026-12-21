package br.com.ciudadlab.hub.modules.anotacao.application.service;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AnotacaoDetalhe;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.CriarAnotacaoComando;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.CriarAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class CriarAnotacaoService implements CriarAnotacaoUseCase {

    private final AnotacaoRepositoryPort anotacaoRepository;
    private final Clock clock;

    public CriarAnotacaoService(AnotacaoRepositoryPort anotacaoRepository, Clock clock) {
        this.anotacaoRepository = anotacaoRepository;
        this.clock = clock;
    }

    @Override
    public AnotacaoDetalhe executar(CriarAnotacaoComando comando) {
        Anotacao anotacao = Anotacao.nova(comando.usuarioId(), comando.texto(), comando.lembrarEm(), clock.instant());
        return AnotacaoDetalhe.de(anotacaoRepository.salvar(anotacao));
    }
}
