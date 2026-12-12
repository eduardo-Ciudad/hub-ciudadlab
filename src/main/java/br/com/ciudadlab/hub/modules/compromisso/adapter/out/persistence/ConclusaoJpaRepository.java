package br.com.ciudadlab.hub.modules.compromisso.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.ConclusaoCompromisso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConclusaoJpaRepository extends JpaRepository<ConclusaoCompromisso, UUID> {

    Optional<ConclusaoCompromisso> findByCompromissoIdAndData(UUID compromissoId, LocalDate data);

    List<ConclusaoCompromisso> findByCompromissoIdInAndData(Collection<UUID> compromissoIds, LocalDate data);
}
