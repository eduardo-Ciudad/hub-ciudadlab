package br.com.ciudadlab.hub.modules.auth.application.port.out;

public interface SenhaEncoderPort {

    String codificar(String senha);

    boolean confere(String senha, String hash);
}
