package br.com.ciudadlab.hub.modules.compromisso.application.port.out;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.ConclusaoCompromisso;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ConclusaoRepositoryPort {

    ConclusaoCompromisso salvar(ConclusaoCompromisso conclusao);

    Optional<ConclusaoCompromisso> buscar(UUID compromissoId, LocalDate data);

    void excluir(ConclusaoCompromisso conclusao);

    Set<UUID> compromissosConcluidosEm(Collection<UUID> compromissoIds, LocalDate data);
}
