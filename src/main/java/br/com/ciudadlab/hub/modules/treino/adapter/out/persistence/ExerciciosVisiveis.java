package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.treino.application.port.out.FiltroExercicios;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

final class ExerciciosVisiveis {

    private static final char ESCAPE = '\\';

    private ExerciciosVisiveis() {
    }

    static Specification<Exercicio> para(UUID usuarioId, FiltroExercicios filtro) {
        return (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            Expression<UUID> dono = root.get("usuarioId");
            Expression<String> nome = root.get("nome");
            Expression<String> nomePt = root.get("nomePt");

            condicoes.add(cb.isTrue(root.<Boolean>get("ativo")));
            condicoes.add(cb.or(cb.isNull(dono), cb.equal(dono, usuarioId)));

            if (filtro.grupoMuscular() != null) {
                condicoes.add(cb.equal(root.get("grupoMuscular"), filtro.grupoMuscular()));
            }
            if (filtro.equipamento() != null) {
                condicoes.add(cb.equal(root.get("equipamento"), filtro.equipamento()));
            }
            if (filtro.busca() != null) {
                String padrao = "%" + escaparLike(filtro.busca().toLowerCase(Locale.ROOT)) + "%";
                condicoes.add(cb.or(
                        cb.like(cb.lower(nome), padrao, ESCAPE),
                        cb.like(cb.lower(cb.coalesce(nomePt, "")), padrao, ESCAPE)));
            }

            if (query != null && !Long.class.equals(query.getResultType())) {
                query.orderBy(
                        cb.asc(cb.<Integer>selectCase().when(cb.isNull(dono), 1).otherwise(0)),
                        cb.asc(cb.lower(cb.coalesce(nomePt, nome))),
                        cb.asc(root.get("id")));
            }

            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }

    static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
