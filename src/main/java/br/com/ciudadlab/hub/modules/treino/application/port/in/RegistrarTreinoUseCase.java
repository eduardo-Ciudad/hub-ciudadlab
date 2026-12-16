package br.com.ciudadlab.hub.modules.treino.application.port.in;

public interface RegistrarTreinoUseCase {

    TreinoRegistrado executar(RegistrarTreinoComando comando);
}
