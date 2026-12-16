package br.com.ciudadlab.hub.modules.treino.application.port.in;

public interface ListarExerciciosUseCase {

    PaginaExercicios executar(ListarExerciciosConsulta consulta);
}
