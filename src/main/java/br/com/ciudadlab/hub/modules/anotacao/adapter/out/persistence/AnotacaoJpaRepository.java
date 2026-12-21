package br.com.ciudadlab.hub.modules.anotacao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AnotacaoJpaRepository extends JpaRepository<Anotacao, UUID> {

    @Query("""
            select a from Anotacao a
            where a.usuarioId = :usuarioId and a.concluidaEm is null
            order by a.lembrarEm asc nulls last, a.criadoEm desc
            """)
    List<Anotacao> listarAbertas(@Param("usuarioId") UUID usuarioId);

    List<Anotacao> findByUsuarioIdAndConcluidaEmIsNotNullOrderByConcluidaEmDesc(UUID usuarioId);
}
