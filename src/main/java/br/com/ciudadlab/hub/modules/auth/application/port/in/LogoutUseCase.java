package br.com.ciudadlab.hub.modules.auth.application.port.in;

public interface LogoutUseCase {

    void executar(String refreshToken);
}
