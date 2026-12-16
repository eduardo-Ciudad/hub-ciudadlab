package br.com.ciudadlab.hub.modules.treino.application.port.in;

public interface EditarFichaUseCase {

    FichaDetalhe executar(EditarFichaComando comando);
}
