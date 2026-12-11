package br.com.ciudadlab.hub.modules.auth.domain.model;

import br.com.ciudadlab.hub.modules.auth.domain.exception.EmailInvalidoException;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String valor) {

    private static final Pattern FORMATO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public Email {
        if (valor == null) {
            throw new EmailInvalidoException();
        }
        valor = valor.strip().toLowerCase(Locale.ROOT);
        if (!FORMATO.matcher(valor).matches()) {
            throw new EmailInvalidoException();
        }
    }
}
