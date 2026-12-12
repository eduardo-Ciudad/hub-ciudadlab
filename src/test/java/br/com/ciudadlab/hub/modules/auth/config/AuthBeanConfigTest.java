package br.com.ciudadlab.hub.modules.auth.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthBeanConfigTest {

    private static String base64ComBytes(int quantidade) {
        return Base64.getEncoder().encodeToString("a".repeat(quantidade).getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void deveCriarChaveHmacSha256ComTrintaEDoisBytes() {
        SecretKey chave = AuthBeanConfig.criarChave(base64ComBytes(32));

        assertThat(chave.getAlgorithm()).isEqualTo("HmacSHA256");
        assertThat(chave.getEncoded()).hasSize(32);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveFalharQuandoSegredoNaoConfigurado(String segredo) {
        assertThatThrownBy(() -> AuthBeanConfig.criarChave(segredo))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("JWT_SECRET não configurado");
    }

    @Test
    void deveFalharQuandoSegredoNaoEstaEmBase64() {
        assertThatThrownBy(() -> AuthBeanConfig.criarChave("isso nao e base64!!"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("JWT_SECRET deve estar em Base64");
    }

    @Test
    void deveFalharQuandoChaveTemMenosDeTrintaEDoisBytes() {
        assertThatThrownBy(() -> AuthBeanConfig.criarChave(base64ComBytes(31)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("JWT_SECRET deve ter pelo menos 32 bytes");
    }
}
