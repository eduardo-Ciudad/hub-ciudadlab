package br.com.ciudadlab.hub.modules.refeicao.domain.model;

import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoInvalidaException;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "registro_refeicao")
public class RegistroRefeicao implements Persistable<UUID> {

    @Id
    private UUID id;
    private UUID refeicaoId;
    private LocalDate data;
    private Instant registradoEm;

    @Transient
    private boolean novo;

    protected RegistroRefeicao() {
    }

    private RegistroRefeicao(UUID id, UUID refeicaoId, LocalDate data, Instant registradoEm, boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.refeicaoId = Objects.requireNonNull(refeicaoId, "refeicaoId");
        this.data = Objects.requireNonNull(data, "data");
        this.registradoEm = Objects.requireNonNull(registradoEm, "registradoEm");
        this.novo = novo;
    }

    public static RegistroRefeicao registrar(Refeicao refeicao, LocalDate data, LocalDate hoje, Instant agora) {
        if (data == null) {
            throw new RefeicaoInvalidaException("Data é obrigatória");
        }
        if (data.isAfter(hoje)) {
            throw new RefeicaoInvalidaException("Não é possível marcar uma refeição de um dia que ainda não chegou");
        }
        return new RegistroRefeicao(UUID.randomUUID(), refeicao.getId(), data, agora, true);
    }

    public static RegistroRefeicao reconstituir(UUID id, UUID refeicaoId, LocalDate data, Instant registradoEm) {
        return new RegistroRefeicao(id, refeicaoId, data, registradoEm, false);
    }

    @PostLoad
    @PostPersist
    void marcarComoPersistido() {
        this.novo = false;
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return novo;
    }

    public UUID getRefeicaoId() {
        return refeicaoId;
    }

    public LocalDate getData() {
        return data;
    }

    public Instant getRegistradoEm() {
        return registradoEm;
    }
}
