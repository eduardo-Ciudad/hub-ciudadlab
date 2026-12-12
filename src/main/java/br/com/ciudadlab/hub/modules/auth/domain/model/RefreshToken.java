package br.com.ciudadlab.hub.modules.auth.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "refresh_token")
public class RefreshToken implements Persistable<UUID> {

    @Id
    private UUID id;
    private UUID usuarioId;
    private String tokenHash;
    private Instant expiraEm;
    private boolean revogado;

    @Transient
    private boolean novo;

    protected RefreshToken() {
    }

    private RefreshToken(UUID id, UUID usuarioId, String tokenHash, Instant expiraEm, boolean revogado, boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.tokenHash = Objects.requireNonNull(tokenHash, "tokenHash");
        this.expiraEm = Objects.requireNonNull(expiraEm, "expiraEm");
        this.revogado = revogado;
        this.novo = novo;
    }

    public static RefreshToken emitir(UUID usuarioId, String tokenHash, Instant agora, Duration validade) {
        return new RefreshToken(UUID.randomUUID(), usuarioId, tokenHash, agora.plus(validade), false, true);
    }

    public static RefreshToken reconstituir(UUID id, UUID usuarioId, String tokenHash, Instant expiraEm, boolean revogado) {
        return new RefreshToken(id, usuarioId, tokenHash, expiraEm, revogado, false);
    }

    public boolean estaValido(Instant agora) {
        return !revogado && agora.isBefore(expiraEm);
    }

    public void revogar() {
        this.revogado = true;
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

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public boolean isRevogado() {
        return revogado;
    }
}
