package br.com.ciudadlab.hub.modules.treino.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;
import java.util.UUID;

@Embeddable
public class ItemFicha {

    @Column(name = "ordem", nullable = false)
    private short ordem;

    @Column(name = "exercicio_id", nullable = false)
    private UUID exercicioId;

    protected ItemFicha() {
    }

    ItemFicha(short ordem, UUID exercicioId) {
        this.ordem = ordem;
        this.exercicioId = Objects.requireNonNull(exercicioId, "exercicioId");
    }

    public short getOrdem() {
        return ordem;
    }

    public UUID getExercicioId() {
        return exercicioId;
    }

    @Override
    public boolean equals(Object outro) {
        return outro instanceof ItemFicha item && ordem == item.ordem && exercicioId.equals(item.exercicioId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ordem, exercicioId);
    }
}
