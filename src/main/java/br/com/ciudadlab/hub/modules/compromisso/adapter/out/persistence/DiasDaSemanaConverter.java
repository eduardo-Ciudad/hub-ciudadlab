package br.com.ciudadlab.hub.modules.compromisso.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.DiasDaSemana;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DiasDaSemanaConverter implements AttributeConverter<DiasDaSemana, Short> {

    @Override
    public Short convertToDatabaseColumn(DiasDaSemana dias) {
        return dias == null ? null : (short) dias.bits();
    }

    @Override
    public DiasDaSemana convertToEntityAttribute(Short bits) {
        return bits == null ? null : DiasDaSemana.deBits(bits);
    }
}
