package br.com.ciudadlab.hub.modules.treino.application.port.in;

public interface EditarExercicioUseCase {

    ExercicioDetalhe executar(EditarExercicioComando comando);
}
