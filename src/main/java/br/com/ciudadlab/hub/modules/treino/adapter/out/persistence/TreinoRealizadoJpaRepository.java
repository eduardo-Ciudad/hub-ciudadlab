package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TreinoRealizadoJpaRepository extends JpaRepository<TreinoRealizado, UUID> {
}
