package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.EditarRefeicaoComando;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.EditarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDetalhe;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoDuplicadaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class EditarRefeicaoService implements EditarRefeicaoUseCase {

    private final RefeicaoRepositoryPort refeicaoRepository;

    public EditarRefeicaoService(RefeicaoRepositoryPort refeicaoRepository) {
        this.refeicaoRepository = refeicaoRepository;
    }

    @Override
    public RefeicaoDetalhe executar(EditarRefeicaoComando comando) {
        Refeicao refeicao = RefeicaoDoUsuario.buscar(refeicaoRepository, comando.usuarioId(), comando.refeicaoId());
        String nome = Refeicao.normalizarNome(comando.nome());

        if (!refeicao.temNome(nome) && refeicaoRepository.existeComNomeEmOutra(comando.usuarioId(), nome, refeicao.getId())) {
            throw new RefeicaoDuplicadaException();
        }

        refeicao.editar(nome, comando.horario());
        return RefeicaoDetalhe.de(refeicaoRepository.salvar(refeicao));
    }
}
