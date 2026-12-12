package br.com.ciudadlab.hub.modules.sessao.application.port.out;

import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SessaoRepositoryPort {

    Sessao salvar(Sessao sessao);

    Optional<Sessao> buscarPorId(UUID id);

    void excluir(Sessao sessao);

    List<Sessao> listarPorPeriodo(UUID usuarioId, Instant de, Instant ate, Set<TipoSessao> tipos);

    List<TotalPorTipo> totaisPorTipo(UUID usuarioId, Instant de, Instant ate, Set<TipoSessao> tipos);
}
