package br.com.ciudadlab.hub.modules.refeicao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.refeicao.domain.model.RegistroRefeicao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroRefeicaoJpaRepository extends JpaRepository<RegistroRefeicao, UUID> {

    Optional<RegistroRefeicao> findByRefeicaoIdAndData(UUID refeicaoId, LocalDate data);

    List<RegistroRefeicao> findByRefeicaoIdInAndData(Collection<UUID> refeicaoIds, LocalDate data);
}
