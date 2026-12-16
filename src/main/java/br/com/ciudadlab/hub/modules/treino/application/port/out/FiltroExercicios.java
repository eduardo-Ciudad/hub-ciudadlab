package br.com.ciudadlab.hub.modules.treino.application.port.out;

import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

public record FiltroExercicios(String busca, GrupoMuscular grupoMuscular, Equipamento equipamento) {

    public FiltroExercicios {
        busca = busca == null || busca.isBlank() ? null : busca.strip();
    }
}
