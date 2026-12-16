package br.com.ciudadlab.hub.modules.treino.application.port.out;

import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FichaTreinoRepositoryPort {

    FichaTreino salvar(FichaTreino ficha);

    Optional<FichaTreino> buscarPorId(UUID id);

    List<FichaTreino> listarAtivasPorUsuario(UUID usuarioId);

    boolean existeAtivaComLetra(UUID usuarioId, String letra);

    boolean existeAtivaComLetraEmOutra(UUID usuarioId, String letra, UUID fichaId);
}
