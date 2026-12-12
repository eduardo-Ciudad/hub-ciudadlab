package br.com.ciudadlab.hub.modules.refeicao.application.port.out;

import br.com.ciudadlab.hub.modules.refeicao.domain.model.RegistroRefeicao;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface RegistroRefeicaoRepositoryPort {

    RegistroRefeicao salvar(RegistroRefeicao registro);

    Optional<RegistroRefeicao> buscar(UUID refeicaoId, LocalDate data);

    void excluir(RegistroRefeicao registro);

    Set<UUID> refeicoesRegistradasEm(Collection<UUID> refeicaoIds, LocalDate data);
}
