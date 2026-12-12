package br.com.ciudadlab.hub.modules.refeicao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefeicaoJpaRepository extends JpaRepository<Refeicao, UUID> {

    List<Refeicao> findByUsuarioIdOrderByHorarioAscNomeAsc(UUID usuarioId);

    List<Refeicao> findByUsuarioIdAndAtivaTrueOrderByHorarioAscNomeAsc(UUID usuarioId);

    boolean existsByUsuarioIdAndNomeIgnoreCase(UUID usuarioId, String nome);

    boolean existsByUsuarioIdAndNomeIgnoreCaseAndIdNot(UUID usuarioId, String nome, UUID id);
}
