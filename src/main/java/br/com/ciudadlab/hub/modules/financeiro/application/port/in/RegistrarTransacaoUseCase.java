package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

public interface RegistrarTransacaoUseCase {

    TransacaoDetalhe executar(RegistrarTransacaoComando comando);
}
