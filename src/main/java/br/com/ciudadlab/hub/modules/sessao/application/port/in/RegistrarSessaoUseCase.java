package br.com.ciudadlab.hub.modules.sessao.application.port.in;

public interface RegistrarSessaoUseCase {

    SessaoRegistrada executar(RegistrarSessaoComando comando);
}
