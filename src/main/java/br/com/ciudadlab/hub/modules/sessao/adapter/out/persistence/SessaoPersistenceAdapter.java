package br.com.ciudadlab.hub.modules.sessao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.TotalPorTipo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
public class SessaoPersistenceAdapter implements SessaoRepositoryPort {

    private final SessaoJpaRepository repository;

    public SessaoPersistenceAdapter(SessaoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Sessao salvar(Sessao sessao) {
        return repository.save(sessao);
    }

    @Override
    public Optional<Sessao> buscarPorId(UUID id) {
        return repository.findById(id);
    }

    @Override
    public void excluir(Sessao sessao) {
        repository.delete(sessao);
    }

    @Override
    public List<Sessao> listarPorPeriodo(UUID usuarioId, Instant de, Instant ate, Set<TipoSessao> tipos) {
        return repository.listarPorPeriodo(usuarioId, de, ate, tipos);
    }

    @Override
    public List<TotalPorTipo> totaisPorTipo(UUID usuarioId, Instant de, Instant ate, Set<TipoSessao> tipos) {
        return repository.totaisPorTipo(usuarioId, de, ate, tipos).stream()
                .map(linha -> new TotalPorTipo(
                        (TipoSessao) linha[0],
                        ((Number) linha[1]).longValue(),
                        ((Number) linha[2]).longValue(),
                        linha[3] == null ? null : (BigDecimal) linha[3]))
                .toList();
    }
}
