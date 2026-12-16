package br.com.ciudadlab.hub.modules.treino.application.port.out;

import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExercicioRepositoryPort {

    Exercicio salvar(Exercicio exercicio);

    Optional<Exercicio> buscarPorId(UUID id);

    List<Exercicio> buscarPorIds(Collection<UUID> ids);

    PaginaDeExercicios listarVisiveis(UUID usuarioId, FiltroExercicios filtro, int pagina, int tamanho);

    boolean existeAtivoComNome(UUID usuarioId, String nome);

    boolean existeAtivoComNomeEmOutro(UUID usuarioId, String nome, UUID exercicioId);
}
