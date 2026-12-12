package br.com.ciudadlab.hub.modules.auth.adapter.out.security;

import br.com.ciudadlab.hub.modules.auth.application.port.out.SenhaEncoderPort;
import org.springframework.security.crypto.password.PasswordEncoder;

public class BCryptSenhaEncoderAdapter implements SenhaEncoderPort {

    private final PasswordEncoder passwordEncoder;

    public BCryptSenhaEncoderAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String codificar(String senha) {
        return passwordEncoder.encode(senha);
    }

    @Override
    public boolean confere(String senha, String hash) {
        return passwordEncoder.matches(senha, hash);
    }
}
