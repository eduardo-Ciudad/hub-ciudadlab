package br.com.ciudadlab.hub.modules.treino.application.port.in;

public interface CriarExercicioUseCase {

    ExercicioDetalhe executar(CriarExercicioComando comando);
}
