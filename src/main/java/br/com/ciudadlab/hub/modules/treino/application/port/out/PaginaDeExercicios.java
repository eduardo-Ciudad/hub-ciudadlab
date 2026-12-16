package br.com.ciudadlab.hub.modules.treino.application.port.out;

import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;

import java.util.List;

public record PaginaDeExercicios(List<Exercicio> itens, long total) {

    public PaginaDeExercicios {
        itens = List.copyOf(itens);
    }
}
