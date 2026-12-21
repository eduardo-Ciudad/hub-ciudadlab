package br.com.ciudadlab.hub.modules.anotacao.application.service;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AnotacaoDetalhe;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.EditarAnotacaoComando;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.EditarAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class EditarAnotacaoService implements EditarAnotacaoUseCase {

    private final AnotacaoRepositoryPort anotacaoRepository;
    private final Clock clock;

    public EditarAnotacaoService(AnotacaoRepositoryPort anotacaoRepository, Clock clock) {
        this.anotacaoRepository = anotacaoRepository;
        this.clock = clock;
    }

    @Override
    public AnotacaoDetalhe executar(EditarAnotacaoComando comando) {
        Anotacao anotacao = AnotacaoDoUsuario.buscar(anotacaoRepository, comando.usuarioId(), comando.anotacaoId());
        anotacao.editar(comando.texto(), comando.lembrarEm(), clock.instant());
        return AnotacaoDetalhe.de(anotacaoRepository.salvar(anotacao));
    }
}
