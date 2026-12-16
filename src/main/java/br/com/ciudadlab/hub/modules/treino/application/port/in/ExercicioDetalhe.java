package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.CategoriaExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.util.List;
import java.util.UUID;

public record ExercicioDetalhe(UUID id, String nome, String nomeOriginal, GrupoMuscular grupoMuscular,
                               Equipamento equipamento, CategoriaExercicio categoria, List<String> imagens,
                               List<String> instrucoes, boolean proprio) {

    public static ExercicioDetalhe de(Exercicio exercicio) {
        return new ExercicioDetalhe(exercicio.getId(), exercicio.nomeExibicao(), exercicio.getNome(),
                exercicio.getGrupoMuscular(), exercicio.getEquipamento(), exercicio.getCategoria(),
                exercicio.imagens(), exercicio.passosInstrucao(), !exercicio.isCatalogo());
    }
}
