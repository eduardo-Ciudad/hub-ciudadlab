package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ExcluirFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Transactional
public class ExcluirFichaService implements ExcluirFichaUseCase {

    private final FichaTreinoRepositoryPort fichaRepository;
    private final Clock clock;

    public ExcluirFichaService(FichaTreinoRepositoryPort fichaRepository, Clock clock) {
        this.fichaRepository = fichaRepository;
        this.clock = clock;
    }

    @Override
    public void executar(UUID usuarioId, UUID fichaId) {
        FichaTreino ficha = FichaDoUsuario.buscar(fichaRepository, usuarioId, fichaId);
        ficha.desativar(clock.instant());
        fichaRepository.salvar(ficha);
    }
}
