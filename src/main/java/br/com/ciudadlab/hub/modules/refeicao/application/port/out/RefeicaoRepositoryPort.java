package br.com.ciudadlab.hub.modules.refeicao.application.port.out;

import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefeicaoRepositoryPort {

    Refeicao salvar(Refeicao refeicao);

    Optional<Refeicao> buscarPorId(UUID id);

    void excluir(Refeicao refeicao);

    List<Refeicao> listarPorUsuario(UUID usuarioId);

    List<Refeicao> listarAtivasPorUsuario(UUID usuarioId);

    boolean existeComNome(UUID usuarioId, String nome);

    boolean existeComNomeEmOutra(UUID usuarioId, String nome, UUID refeicaoId);
}
