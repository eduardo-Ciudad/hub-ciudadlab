package br.com.ciudadlab.hub.modules.auth.adapter.out.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class BCryptSenhaEncoderAdapterTest {

    private final BCryptSenhaEncoderAdapter adapter = new BCryptSenhaEncoderAdapter(new BCryptPasswordEncoder());

    @Test
    void deveGerarHashBCryptDiferenteDaSenha() {
        String hash = adapter.codificar("senhaForte123");

        assertThat(hash).isNotEqualTo("senhaForte123").startsWith("$2");
    }

    @Test
    void deveGerarHashesDiferentesParaAMesmaSenha() {
        assertThat(adapter.codificar("senhaForte123")).isNotEqualTo(adapter.codificar("senhaForte123"));
    }

    @Test
    void deveConferirSenhaCorreta() {
        String hash = adapter.codificar("senhaForte123");

        assertThat(adapter.confere("senhaForte123", hash)).isTrue();
    }

    @Test
    void deveRecusarSenhaErrada() {
        String hash = adapter.codificar("senhaForte123");

        assertThat(adapter.confere("outraSenha", hash)).isFalse();
    }
}
