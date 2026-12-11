package br.com.ciudadlab.hub.modules.auth.domain.model;

import br.com.ciudadlab.hub.modules.auth.domain.exception.EmailInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTest {

    @Test
    void deveCriarEmailValido() {
        Email email = new Email("eduardo@email.com");

        assertThat(email.valor()).isEqualTo("eduardo@email.com");
    }

    @Test
    void deveNormalizarEspacosEMaiusculas() {
        Email email = new Email("  Eduardo@Email.COM ");

        assertThat(email.valor()).isEqualTo("eduardo@email.com");
    }

    @Test
    void emailsComMesmoValorNormalizadoDevemSerIguais() {
        assertThat(new Email("EDUARDO@email.com")).isEqualTo(new Email("eduardo@email.com"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "eduardo", "eduardo@", "@email.com", "eduardo@email", "edu ardo@email.com", "eduardo@@email.com"})
    void deveRejeitarEmailInvalido(String valor) {
        assertThatThrownBy(() -> new Email(valor))
                .isInstanceOf(EmailInvalidoException.class);
    }
}
