package br.com.ciudadlab.hub.modules.treino.domain.model;

import java.util.UUID;

public record FichaDoTreino(UUID id, String letra, String titulo) {

    public static FichaDoTreino de(FichaTreino ficha) {
        return new FichaDoTreino(ficha.getId(), ficha.getLetra(), ficha.getTitulo());
    }

    public String tituloDaSessao() {
        return "Treino " + letra + " · " + titulo;
    }
}
