package br.com.ciudadlab.hub.modules.anotacao.application.port.in;

public interface CriarAnotacaoUseCase {

    AnotacaoDetalhe executar(CriarAnotacaoComando comando);
}
