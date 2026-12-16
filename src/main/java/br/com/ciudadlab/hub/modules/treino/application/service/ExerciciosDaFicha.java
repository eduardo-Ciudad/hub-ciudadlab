package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaResumo;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ItemFichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExerciciosIndisponiveisException;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

final class ExerciciosDaFicha {

    private ExerciciosDaFicha() {
    }

    static Map<UUID, Exercicio> carregar(ExercicioRepositoryPort repository, Collection<UUID> exercicioIds) {
        if (exercicioIds.isEmpty()) {
            return Map.of();
        }
        return repository.buscarPorIds(exercicioIds).stream()
                .collect(Collectors.toMap(Exercicio::getId, Function.identity(), (primeiro, segundo) -> primeiro));
    }

    static void exigirDisponiveis(UUID usuarioId, List<UUID> exercicioIds, Map<UUID, Exercicio> exercicios) {
        List<UUID> indisponiveis = exercicioIds.stream()
                .filter(id -> !exercicios.containsKey(id) || !exercicios.get(id).visivelPara(usuarioId))
                .toList();
        if (!indisponiveis.isEmpty()) {
            throw new ExerciciosIndisponiveisException(indisponiveis);
        }
    }

    static FichaDetalhe detalhar(FichaTreino ficha, UUID usuarioId, Map<UUID, Exercicio> exercicios) {
        List<ItemFichaDetalhe> itens = ficha.exercicioIds().stream()
                .map(exercicios::get)
                .filter(Objects::nonNull)
                .map(exercicio -> new ItemFichaDetalhe(exercicio.getId(), exercicio.nomeExibicao(),
                        exercicio.getGrupoMuscular(), exercicio.getEquipamento(),
                        exercicio.imagens().stream().findFirst().orElse(null), exercicio.visivelPara(usuarioId)))
                .toList();
        return new FichaDetalhe(ficha.getId(), ficha.getLetra(), ficha.getTitulo(), ficha.getDescricao(), itens);
    }

    static FichaResumo resumir(FichaTreino ficha, Map<UUID, Exercicio> exercicios) {
        List<UUID> ids = ficha.exercicioIds();
        List<GrupoMuscular> grupos = ids.stream()
                .map(exercicios::get)
                .filter(Objects::nonNull)
                .map(Exercicio::getGrupoMuscular)
                .collect(Collectors.toCollection(LinkedHashSet::new))
                .stream()
                .toList();
        return new FichaResumo(ficha.getId(), ficha.getLetra(), ficha.getTitulo(), ficha.getDescricao(), ids.size(),
                grupos);
    }
}
