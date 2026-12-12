package br.com.ciudadlab.hub.modules.auth.application.port.in;

public interface RegistrarUsuarioUseCase {

    UsuarioRegistrado executar(RegistrarUsuarioComando comando);
}
