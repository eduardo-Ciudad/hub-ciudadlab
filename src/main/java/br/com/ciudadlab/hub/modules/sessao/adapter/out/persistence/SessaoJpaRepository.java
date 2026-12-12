package br.com.ciudadlab.hub.modules.sessao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SessaoJpaRepository extends JpaRepository<Sessao, UUID> {

    @Query("""
            select s from Sessao s
            where s.usuarioId = :usuarioId and s.inicio >= :de and s.inicio < :ate and s.tipo in :tipos
            order by s.inicio desc
            """)
    List<Sessao> listarPorPeriodo(@Param("usuarioId") UUID usuarioId,
                                  @Param("de") Instant de,
                                  @Param("ate") Instant ate,
                                  @Param("tipos") Collection<TipoSessao> tipos);

    @Query("""
            select s.tipo, count(s), sum(s.duracaoSegundos), sum(s.distanciaKm)
            from Sessao s
            where s.usuarioId = :usuarioId and s.inicio >= :de and s.inicio < :ate and s.tipo in :tipos
            group by s.tipo
            """)
    List<Object[]> totaisPorTipo(@Param("usuarioId") UUID usuarioId,
                                 @Param("de") Instant de,
                                 @Param("ate") Instant ate,
                                 @Param("tipos") Collection<TipoSessao> tipos);
}
