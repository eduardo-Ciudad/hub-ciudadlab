package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarExercicioComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioDuplicadoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class CriarExercicioService implements CriarExercicioUseCase {

    private final ExercicioRepositoryPort exercicioRepository;
    private final Clock clock;

    public CriarExercicioService(ExercicioRepositoryPort exercicioRepository, Clock clock) {
        this.exercicioRepository = exercicioRepository;
        this.clock = clock;
    }

    @Override
    public ExercicioDetalhe executar(CriarExercicioComando comando) {
        String nome = Exercicio.normalizarNome(comando.nome());

        if (exercicioRepository.existeAtivoComNome(comando.usuarioId(), nome)) {
            throw new ExercicioDuplicadoException();
        }

        Exercicio exercicio = Exercicio.proprio(comando.usuarioId(), nome, comando.grupoMuscular(),
                comando.equipamento(), clock.instant());
        return ExercicioDetalhe.de(exercicioRepository.salvar(exercicio));
    }
}
