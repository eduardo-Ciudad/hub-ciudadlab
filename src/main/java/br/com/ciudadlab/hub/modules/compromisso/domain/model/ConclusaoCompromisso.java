package br.com.ciudadlab.hub.modules.compromisso.domain.model;

import br.com.ciudadlab.hub.modules.compromisso.domain.exception.ConclusaoInvalidaException;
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
@Table(name = "compromisso_conclusao")
public class ConclusaoCompromisso implements Persistable<UUID> {

    @Id
    private UUID id;
    private UUID compromissoId;
    private LocalDate data;
    private Instant concluidoEm;

    @Transient
    private boolean novo;

    protected ConclusaoCompromisso() {
    }

    private ConclusaoCompromisso(UUID id, UUID compromissoId, LocalDate data, Instant concluidoEm, boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.compromissoId = Objects.requireNonNull(compromissoId, "compromissoId");
        this.data = Objects.requireNonNull(data, "data");
        this.concluidoEm = Objects.requireNonNull(concluidoEm, "concluidoEm");
        this.novo = novo;
    }

    public static ConclusaoCompromisso registrar(Compromisso compromisso, LocalDate data, LocalDate hoje, Instant agora) {
        if (data == null) {
            throw new ConclusaoInvalidaException("Data é obrigatória");
        }
        if (data.isAfter(hoje)) {
            throw new ConclusaoInvalidaException("Não é possível concluir um dia que ainda não chegou");
        }
        if (!compromisso.ocorreEm(data)) {
            throw new ConclusaoInvalidaException("Este compromisso não acontece neste dia da semana");
        }
        return new ConclusaoCompromisso(UUID.randomUUID(), compromisso.getId(), data, agora, true);
    }

    public static ConclusaoCompromisso reconstituir(UUID id, UUID compromissoId, LocalDate data, Instant concluidoEm) {
        return new ConclusaoCompromisso(id, compromissoId, data, concluidoEm, false);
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

    public UUID getCompromissoId() {
        return compromissoId;
    }

    public LocalDate getData() {
        return data;
    }

    public Instant getConcluidoEm() {
        return concluidoEm;
    }
}
