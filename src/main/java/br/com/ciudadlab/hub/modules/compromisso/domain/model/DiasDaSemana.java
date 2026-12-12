package br.com.ciudadlab.hub.modules.compromisso.domain.model;

import br.com.ciudadlab.hub.modules.compromisso.domain.exception.DiasDaSemanaInvalidoException;

import java.time.DayOfWeek;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public record DiasDaSemana(Set<DayOfWeek> dias) {

    private static final int TODOS_OS_BITS = 127;

    public DiasDaSemana {
        if (dias == null || dias.isEmpty()) {
            throw new DiasDaSemanaInvalidoException("Escolha pelo menos um dia da semana");
        }
        for (DayOfWeek dia : dias) {
            if (dia == null) {
                throw new DiasDaSemanaInvalidoException("Dia da semana inválido");
            }
        }
        dias = Collections.unmodifiableSet(EnumSet.copyOf(dias));
    }

    public static DiasDaSemana de(DayOfWeek primeiro, DayOfWeek... outros) {
        return new DiasDaSemana(EnumSet.of(primeiro, outros));
    }

    public static DiasDaSemana todos() {
        return new DiasDaSemana(EnumSet.allOf(DayOfWeek.class));
    }

    public static DiasDaSemana deBits(int bits) {
        if (bits < 1 || bits > TODOS_OS_BITS) {
            throw new DiasDaSemanaInvalidoException("Combinação de dias inválida: " + bits);
        }
        EnumSet<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);
        for (DayOfWeek dia : DayOfWeek.values()) {
            if ((bits & bitDe(dia)) != 0) {
                dias.add(dia);
            }
        }
        return new DiasDaSemana(dias);
    }

    public int bits() {
        int bits = 0;
        for (DayOfWeek dia : dias) {
            bits |= bitDe(dia);
        }
        return bits;
    }

    public boolean contem(DayOfWeek dia) {
        return dias.contains(dia);
    }

    public List<DayOfWeek> emOrdem() {
        return List.copyOf(dias);
    }

    private static int bitDe(DayOfWeek dia) {
        return 1 << (dia.getValue() - 1);
    }
}
