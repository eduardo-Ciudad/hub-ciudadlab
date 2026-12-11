package br.com.ciudadlab.hub.modules.financeiro.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TransacaoJpaRepository extends JpaRepository<Transacao, UUID> {

    List<Transacao> findByUsuarioIdAndDataBetweenOrderByDataDescCriadoEmDesc(UUID usuarioId, LocalDate inicio, LocalDate fim);

    @Query("""
            select t.tipo, sum(t.valor), count(t)
            from Transacao t
            where t.usuarioId = :usuarioId and t.data between :inicio and :fim
            group by t.tipo
            """)
    List<Object[]> totaisPorTipoNoPeriodo(@Param("usuarioId") UUID usuarioId,
                                          @Param("inicio") LocalDate inicio,
                                          @Param("fim") LocalDate fim);

    @Query("""
            select t.tipo, sum(t.valor), count(t)
            from Transacao t
            where t.usuarioId = :usuarioId
            group by t.tipo
            """)
    List<Object[]> totaisPorTipo(@Param("usuarioId") UUID usuarioId);
}
