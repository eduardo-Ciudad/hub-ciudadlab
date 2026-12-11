package br.com.ciudadlab.hub.modules.auth.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update RefreshToken r set r.revogado = true where r.usuarioId = :usuarioId and r.revogado = false")
    int revogarTodosAtivosDoUsuario(@Param("usuarioId") UUID usuarioId);
}
