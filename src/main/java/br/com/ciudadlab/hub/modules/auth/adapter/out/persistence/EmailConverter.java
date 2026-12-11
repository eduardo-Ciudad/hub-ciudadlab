package br.com.ciudadlab.hub.modules.auth.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EmailConverter implements AttributeConverter<Email, String> {

    @Override
    public String convertToDatabaseColumn(Email email) {
        return email == null ? null : email.valor();
    }

    @Override
    public Email convertToEntityAttribute(String valor) {
        return valor == null ? null : new Email(valor);
    }
}
