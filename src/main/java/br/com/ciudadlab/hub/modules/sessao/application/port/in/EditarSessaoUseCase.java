package br.com.ciudadlab.hub.modules.sessao.application.port.in;

public interface EditarSessaoUseCase {

    SessaoDetalhe executar(EditarSessaoComando comando);
}
