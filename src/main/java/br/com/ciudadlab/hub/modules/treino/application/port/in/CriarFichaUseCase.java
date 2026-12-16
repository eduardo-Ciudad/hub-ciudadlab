package br.com.ciudadlab.hub.modules.treino.application.port.in;

public interface CriarFichaUseCase {

    FichaDetalhe executar(CriarFichaComando comando);
}
