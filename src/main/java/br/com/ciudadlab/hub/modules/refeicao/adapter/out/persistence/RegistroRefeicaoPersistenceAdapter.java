package br.com.ciudadlab.hub.modules.refeicao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RegistroRefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.RegistroRefeicao;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RegistroRefeicaoPersistenceAdapter implements RegistroRefeicaoRepositoryPort {

    private final RegistroRefeicaoJpaRepository repository;

    public RegistroRefeicaoPersistenceAdapter(RegistroRefeicaoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public RegistroRefeicao salvar(RegistroRefeicao registro) {
        return repository.save(registro);
    }

    @Override
    public Optional<RegistroRefeicao> buscar(UUID refeicaoId, LocalDate data) {
        return repository.findByRefeicaoIdAndData(refeicaoId, data);
    }

    @Override
    public void excluir(RegistroRefeicao registro) {
        repository.delete(registro);
    }

    @Override
    public Set<UUID> refeicoesRegistradasEm(Collection<UUID> refeicaoIds, LocalDate data) {
        if (refeicaoIds.isEmpty()) {
            return Set.of();
        }
        return repository.findByRefeicaoIdInAndData(refeicaoIds, data).stream()
                .map(RegistroRefeicao::getRefeicaoId)
                .collect(Collectors.toUnmodifiableSet());
    }
}
