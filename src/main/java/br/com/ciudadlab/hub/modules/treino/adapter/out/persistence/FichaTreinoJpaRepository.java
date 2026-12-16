package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FichaTreinoJpaRepository extends JpaRepository<FichaTreino, UUID> {

    @EntityGraph(attributePaths = "itens")
    List<FichaTreino> findByUsuarioIdAndAtivaTrueOrderByLetraAsc(UUID usuarioId);

    boolean existsByUsuarioIdAndLetraAndAtivaTrue(UUID usuarioId, String letra);

    boolean existsByUsuarioIdAndLetraAndAtivaTrueAndIdNot(UUID usuarioId, String letra, UUID id);
}
