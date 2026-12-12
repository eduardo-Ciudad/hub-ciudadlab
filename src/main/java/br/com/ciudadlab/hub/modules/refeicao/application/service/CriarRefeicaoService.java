package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.CriarRefeicaoComando;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.CriarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDetalhe;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoDuplicadaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class CriarRefeicaoService implements CriarRefeicaoUseCase {

    private final RefeicaoRepositoryPort refeicaoRepository;
    private final Clock clock;

    public CriarRefeicaoService(RefeicaoRepositoryPort refeicaoRepository, Clock clock) {
        this.refeicaoRepository = refeicaoRepository;
        this.clock = clock;
    }

    @Override
    public RefeicaoDetalhe executar(CriarRefeicaoComando comando) {
        String nome = Refeicao.normalizarNome(comando.nome());

        if (refeicaoRepository.existeComNome(comando.usuarioId(), nome)) {
            throw new RefeicaoDuplicadaException();
        }

        Refeicao refeicao = Refeicao.nova(comando.usuarioId(), nome, comando.horario(), clock.instant());
        return RefeicaoDetalhe.de(refeicaoRepository.salvar(refeicao));
    }
}
