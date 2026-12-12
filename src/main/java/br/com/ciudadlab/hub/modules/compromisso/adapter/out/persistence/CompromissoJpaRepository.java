package br.com.ciudadlab.hub.modules.compromisso.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CompromissoJpaRepository extends JpaRepository<Compromisso, UUID> {

    List<Compromisso> findByUsuarioIdOrderByHorarioAscTituloAsc(UUID usuarioId);

    List<Compromisso> findByUsuarioIdAndAtivoTrueOrderByHorarioAscTituloAsc(UUID usuarioId);
}
