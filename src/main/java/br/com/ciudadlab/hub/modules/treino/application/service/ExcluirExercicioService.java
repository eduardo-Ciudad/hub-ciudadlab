package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ExcluirExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
public class ExcluirExercicioService implements ExcluirExercicioUseCase {

    private final ExercicioRepositoryPort exercicioRepository;

    public ExcluirExercicioService(ExercicioRepositoryPort exercicioRepository) {
        this.exercicioRepository = exercicioRepository;
    }

    @Override
    public void executar(UUID usuarioId, UUID exercicioId) {
        Exercicio exercicio = ExercicioDoUsuario.proprio(exercicioRepository, usuarioId, exercicioId);
        exercicio.desativar();
        exercicioRepository.salvar(exercicio);
    }
}
