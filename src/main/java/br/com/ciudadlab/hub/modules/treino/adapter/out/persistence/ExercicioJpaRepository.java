package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface ExercicioJpaRepository extends JpaRepository<Exercicio, UUID>, JpaSpecificationExecutor<Exercicio> {

    boolean existsByUsuarioIdAndAtivoTrueAndNomeIgnoreCase(UUID usuarioId, String nome);

    boolean existsByUsuarioIdAndAtivoTrueAndNomeIgnoreCaseAndIdNot(UUID usuarioId, String nome, UUID id);
}
