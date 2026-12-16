package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class BuscarFichaService implements BuscarFichaUseCase {

    private final FichaTreinoRepositoryPort fichaRepository;
    private final ExercicioRepositoryPort exercicioRepository;

    public BuscarFichaService(FichaTreinoRepositoryPort fichaRepository, ExercicioRepositoryPort exercicioRepository) {
        this.fichaRepository = fichaRepository;
        this.exercicioRepository = exercicioRepository;
    }

    @Override
    public FichaDetalhe executar(UUID usuarioId, UUID fichaId) {
        FichaTreino ficha = FichaDoUsuario.buscar(fichaRepository, usuarioId, fichaId);
        return ExerciciosDaFicha.detalhar(ficha, usuarioId,
                ExerciciosDaFicha.carregar(exercicioRepository, ficha.exercicioIds()));
    }
}
