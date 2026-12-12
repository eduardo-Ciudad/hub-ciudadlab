package br.com.ciudadlab.hub.modules.sessao.domain.model;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

public enum TipoSessao {
    CORRIDA(Modulo.FITNESS),
    ACADEMIA(Modulo.FITNESS),
    OUTRO_TREINO(Modulo.FITNESS),
    ESTUDO(Modulo.ESTUDO);

    private final Modulo modulo;

    TipoSessao(Modulo modulo) {
        this.modulo = modulo;
    }

    public Modulo modulo() {
        return modulo;
    }

    public boolean aceitaDistancia() {
        return this == CORRIDA;
    }

    public static Set<TipoSessao> doModulo(Modulo modulo) {
        if (modulo == null) {
            return EnumSet.allOf(TipoSessao.class);
        }
        return Arrays.stream(values())
                .filter(tipo -> tipo.modulo == modulo)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(TipoSessao.class)));
    }
}
