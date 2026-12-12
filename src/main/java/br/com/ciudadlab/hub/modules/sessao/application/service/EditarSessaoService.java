package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.EditarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.EditarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class EditarSessaoService implements EditarSessaoUseCase {

    private final SessaoRepositoryPort sessaoRepository;

    public EditarSessaoService(SessaoRepositoryPort sessaoRepository) {
        this.sessaoRepository = sessaoRepository;
    }

    @Override
    public SessaoDetalhe executar(EditarSessaoComando comando) {
        Sessao sessao = SessaoDoUsuario.buscar(sessaoRepository, comando.usuarioId(), comando.sessaoId());

        sessao.editar(comando.titulo(), comando.observacao(), comando.distanciaKm());

        return SessaoDetalhe.de(sessaoRepository.salvar(sessao));
    }
}
