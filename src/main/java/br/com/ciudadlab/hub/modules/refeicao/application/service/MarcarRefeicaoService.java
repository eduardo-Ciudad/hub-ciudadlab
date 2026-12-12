package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.MarcarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RegistroRefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.RegistroRefeicao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Transactional
public class MarcarRefeicaoService implements MarcarRefeicaoUseCase {

    private final RefeicaoRepositoryPort refeicaoRepository;
    private final RegistroRefeicaoRepositoryPort registroRepository;
    private final Clock clock;

    public MarcarRefeicaoService(RefeicaoRepositoryPort refeicaoRepository,
                                 RegistroRefeicaoRepositoryPort registroRepository,
                                 Clock clock) {
        this.refeicaoRepository = refeicaoRepository;
        this.registroRepository = registroRepository;
        this.clock = clock;
    }

    @Override
    public void executar(UUID usuarioId, UUID refeicaoId, LocalDate data) {
        Refeicao refeicao = RefeicaoDoUsuario.buscar(refeicaoRepository, usuarioId, refeicaoId);

        if (data != null && registroRepository.buscar(refeicao.getId(), data).isPresent()) {
            return;
        }

        registroRepository.salvar(RegistroRefeicao.registrar(refeicao, data, RefeicaoDoUsuario.hoje(clock), clock.instant()));
    }
}
