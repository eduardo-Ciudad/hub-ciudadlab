package br.com.ciudadlab.hub.modules.anotacao.application.port.in;

public interface EditarAnotacaoUseCase {

    AnotacaoDetalhe executar(EditarAnotacaoComando comando);
}
