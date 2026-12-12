package br.com.ciudadlab.hub.modules.feed.domain.model;

public record Progresso(int concluidos, int total) {

    public Progresso {
        if (concluidos < 0 || total < 0 || concluidos > total) {
            throw new IllegalArgumentException("Progresso inválido: " + concluidos + " de " + total);
        }
    }

    public static Progresso somar(Progresso primeiro, Progresso segundo) {
        return new Progresso(primeiro.concluidos + segundo.concluidos, primeiro.total + segundo.total);
    }
}
