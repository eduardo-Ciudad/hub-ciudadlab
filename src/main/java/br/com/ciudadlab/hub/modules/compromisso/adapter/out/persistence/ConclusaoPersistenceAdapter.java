package br.com.ciudadlab.hub.modules.compromisso.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.compromisso.application.port.out.ConclusaoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.ConclusaoCompromisso;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ConclusaoPersistenceAdapter implements ConclusaoRepositoryPort {

    private final ConclusaoJpaRepository repository;

    public ConclusaoPersistenceAdapter(ConclusaoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public ConclusaoCompromisso salvar(ConclusaoCompromisso conclusao) {
        return repository.save(conclusao);
    }

    @Override
    public Optional<ConclusaoCompromisso> buscar(UUID compromissoId, LocalDate data) {
        return repository.findByCompromissoIdAndData(compromissoId, data);
    }

    @Override
    public void excluir(ConclusaoCompromisso conclusao) {
        repository.delete(conclusao);
    }

    @Override
    public Set<UUID> compromissosConcluidosEm(Collection<UUID> compromissoIds, LocalDate data) {
        if (compromissoIds.isEmpty()) {
            return Set.of();
        }
        return repository.findByCompromissoIdInAndData(compromissoIds, data).stream()
                .map(ConclusaoCompromisso::getCompromissoId)
                .collect(Collectors.toUnmodifiableSet());
    }
}
