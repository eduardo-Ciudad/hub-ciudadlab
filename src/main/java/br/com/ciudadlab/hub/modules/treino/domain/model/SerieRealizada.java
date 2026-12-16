package br.com.ciudadlab.hub.modules.treino.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class SerieRealizada {

    @Column(name = "exercicio_id", nullable = false)
    private UUID exercicioId;

    @Column(name = "ordem_exercicio", nullable = false)
    private short ordemExercicio;

    @Column(name = "numero", nullable = false)
    private short numero;

    @Column(name = "repeticoes", nullable = false)
    private short repeticoes;

    @Column(name = "carga_kg", precision = 6, scale = 2)
    private BigDecimal cargaKg;

    protected SerieRealizada() {
    }

    SerieRealizada(UUID exercicioId, short ordemExercicio, short numero, short repeticoes, BigDecimal cargaKg) {
        this.exercicioId = Objects.requireNonNull(exercicioId, "exercicioId");
        this.ordemExercicio = ordemExercicio;
        this.numero = numero;
        this.repeticoes = repeticoes;
        this.cargaKg = cargaKg;
    }

    public BigDecimal volumeKg() {
        return cargaKg == null ? BigDecimal.ZERO : cargaKg.multiply(BigDecimal.valueOf(repeticoes));
    }

    public UUID getExercicioId() {
        return exercicioId;
    }

    public short getOrdemExercicio() {
        return ordemExercicio;
    }

    public short getNumero() {
        return numero;
    }

    public short getRepeticoes() {
        return repeticoes;
    }

    public BigDecimal getCargaKg() {
        return cargaKg;
    }

    @Override
    public boolean equals(Object outro) {
        return outro instanceof SerieRealizada serie
                && exercicioId.equals(serie.exercicioId)
                && ordemExercicio == serie.ordemExercicio
                && numero == serie.numero
                && repeticoes == serie.repeticoes
                && Objects.equals(cargaKg, serie.cargaKg);
    }

    @Override
    public int hashCode() {
        return Objects.hash(exercicioId, ordemExercicio, numero, repeticoes, cargaKg);
    }
}
