package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarExercicioComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioDuplicadoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class EditarExercicioService implements EditarExercicioUseCase {

    private final ExercicioRepositoryPort exercicioRepository;

    public EditarExercicioService(ExercicioRepositoryPort exercicioRepository) {
        this.exercicioRepository = exercicioRepository;
    }

    @Override
    public ExercicioDetalhe executar(EditarExercicioComando comando) {
        Exercicio exercicio = ExercicioDoUsuario.proprio(exercicioRepository, comando.usuarioId(),
                comando.exercicioId());
        String nome = Exercicio.normalizarNome(comando.nome());

        if (!exercicio.temNome(nome)
                && exercicioRepository.existeAtivoComNomeEmOutro(comando.usuarioId(), nome, exercicio.getId())) {
            throw new ExercicioDuplicadoException();
        }

        exercicio.editar(nome, comando.grupoMuscular(), comando.equipamento());
        return ExercicioDetalhe.de(exercicioRepository.salvar(exercicio));
    }
}
