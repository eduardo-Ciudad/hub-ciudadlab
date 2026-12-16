package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class BuscarExercicioService implements BuscarExercicioUseCase {

    private final ExercicioRepositoryPort exercicioRepository;

    public BuscarExercicioService(ExercicioRepositoryPort exercicioRepository) {
        this.exercicioRepository = exercicioRepository;
    }

    @Override
    public ExercicioDetalhe executar(UUID usuarioId, UUID exercicioId) {
        return ExercicioDetalhe.de(ExercicioDoUsuario.visivel(exercicioRepository, usuarioId, exercicioId));
    }
}
