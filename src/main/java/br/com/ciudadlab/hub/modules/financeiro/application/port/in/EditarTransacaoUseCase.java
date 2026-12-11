package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

public interface EditarTransacaoUseCase {

    TransacaoDetalhe executar(EditarTransacaoComando comando);
}
