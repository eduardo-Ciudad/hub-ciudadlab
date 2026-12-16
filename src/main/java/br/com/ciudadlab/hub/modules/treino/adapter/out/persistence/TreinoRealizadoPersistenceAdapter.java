package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.treino.application.port.out.SerieAnterior;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.UltimaExecucao;
import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.SerieDoHistorico;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class TreinoRealizadoPersistenceAdapter implements TreinoRealizadoRepositoryPort {

    private static final String ULTIMAS_EXECUCOES = """
            WITH ultima AS (
                SELECT DISTINCT ON (s.exercicio_id) s.exercicio_id, s.sessao_id, se.inicio
                FROM serie_realizada s
                JOIN treino_realizado t ON t.sessao_id = s.sessao_id
                JOIN sessao se ON se.id = s.sessao_id
                WHERE t.usuario_id = :usuarioId AND s.exercicio_id IN (:exercicioIds)
                ORDER BY s.exercicio_id, se.inicio DESC
            )
            SELECT u.exercicio_id, u.inicio, s.numero, s.repeticoes, s.carga_kg
            FROM ultima u
            JOIN serie_realizada s ON s.sessao_id = u.sessao_id AND s.exercicio_id = u.exercicio_id
            ORDER BY u.exercicio_id, s.numero
            """;

    private static final String SERIES_NO_PERIODO = """
            SELECT s.sessao_id, se.inicio, se.duracao_segundos, s.exercicio_id, s.repeticoes, s.carga_kg
            FROM serie_realizada s
            JOIN treino_realizado t ON t.sessao_id = s.sessao_id
            JOIN sessao se ON se.id = s.sessao_id
            WHERE t.usuario_id = :usuarioId AND se.inicio >= :de AND se.inicio < :ate
            """;

    private static final String FILTRO_EXERCICIO = " AND s.exercicio_id = :exercicioId";

    private static final String ORDEM_SERIES = " ORDER BY se.inicio, s.ordem_exercicio, s.numero";

    private static final String MELHOR_FORCA_ANTES = """
            SELECT s.exercicio_id, MAX(ROUND(s.carga_kg * (30 + s.repeticoes) / 30, 1)) AS forca
            FROM serie_realizada s
            JOIN treino_realizado t ON t.sessao_id = s.sessao_id
            JOIN sessao se ON se.id = s.sessao_id
            WHERE t.usuario_id = :usuarioId AND se.inicio < :antes AND s.carga_kg > 0 AND s.repeticoes <= 12
            GROUP BY s.exercicio_id
            """;

    private final TreinoRealizadoJpaRepository repository;
    private final NamedParameterJdbcTemplate jdbc;

    public TreinoRealizadoPersistenceAdapter(TreinoRealizadoJpaRepository repository, NamedParameterJdbcTemplate jdbc) {
        this.repository = repository;
        this.jdbc = jdbc;
    }

    @Override
    public TreinoRealizado salvar(TreinoRealizado treino) {
        return repository.save(treino);
    }

    @Override
    public Optional<TreinoRealizado> buscarPorSessaoId(UUID sessaoId) {
        return repository.findById(sessaoId);
    }

    @Override
    public List<UltimaExecucao> ultimasExecucoes(UUID usuarioId, Collection<UUID> exercicioIds) {
        if (exercicioIds.isEmpty()) {
            return List.of();
        }
        repository.flush();

        var parametros = new MapSqlParameterSource()
                .addValue("usuarioId", usuarioId)
                .addValue("exercicioIds", exercicioIds);

        Map<UUID, Instant> datas = new LinkedHashMap<>();
        Map<UUID, List<SerieAnterior>> series = new LinkedHashMap<>();
        jdbc.query(ULTIMAS_EXECUCOES, parametros, linha -> {
            UUID exercicioId = linha.getObject("exercicio_id", UUID.class);
            datas.putIfAbsent(exercicioId, linha.getObject("inicio", OffsetDateTime.class).toInstant());
            series.computeIfAbsent(exercicioId, id -> new ArrayList<>()).add(new SerieAnterior(
                    linha.getInt("numero"), linha.getInt("repeticoes"), linha.getBigDecimal("carga_kg")));
        });

        return datas.entrySet().stream()
                .map(entrada -> new UltimaExecucao(entrada.getKey(), entrada.getValue(),
                        series.get(entrada.getKey())))
                .toList();
    }

    @Override
    public List<SerieDoHistorico> seriesNoPeriodo(UUID usuarioId, Instant de, Instant ate, UUID exercicioId) {
        repository.flush();

        var parametros = new MapSqlParameterSource()
                .addValue("usuarioId", usuarioId)
                .addValue("de", utc(de))
                .addValue("ate", utc(ate));
        String sql = SERIES_NO_PERIODO;
        if (exercicioId != null) {
            sql += FILTRO_EXERCICIO;
            parametros.addValue("exercicioId", exercicioId);
        }

        return jdbc.query(sql + ORDEM_SERIES, parametros, (linha, numero) -> new SerieDoHistorico(
                linha.getObject("sessao_id", UUID.class),
                linha.getObject("inicio", OffsetDateTime.class).toInstant(),
                linha.getInt("duracao_segundos"),
                linha.getObject("exercicio_id", UUID.class),
                linha.getInt("repeticoes"),
                linha.getBigDecimal("carga_kg")));
    }

    @Override
    public Map<UUID, BigDecimal> melhorForcaAntes(UUID usuarioId, Instant antes) {
        repository.flush();

        var parametros = new MapSqlParameterSource()
                .addValue("usuarioId", usuarioId)
                .addValue("antes", utc(antes));

        Map<UUID, BigDecimal> melhores = new LinkedHashMap<>();
        jdbc.query(MELHOR_FORCA_ANTES, parametros, linha -> {
            melhores.put(linha.getObject("exercicio_id", UUID.class), linha.getBigDecimal("forca"));
        });
        return melhores;
    }

    private static OffsetDateTime utc(Instant instante) {
        return OffsetDateTime.ofInstant(instante, ZoneOffset.UTC);
    }
}
