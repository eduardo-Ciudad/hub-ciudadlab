package br.com.ciudadlab.hub.modules.auth.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class RefreshToken {

    private final UUID id;
    private final UUID usuarioId;
    private final String tokenHash;
    private final Instant expiraEm;
    private boolean revogado;

    private RefreshToken(UUID id, UUID usuarioId, String tokenHash, Instant expiraEm, boolean revogado) {
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.tokenHash = Objects.requireNonNull(tokenHash, "tokenHash");
        this.expiraEm = Objects.requireNonNull(expiraEm, "expiraEm");
        this.revogado = revogado;
    }

    public static RefreshToken emitir(UUID usuarioId, String tokenHash, Instant agora, Duration validade) {
        return new RefreshToken(UUID.randomUUID(), usuarioId, tokenHash, agora.plus(validade), false);
    }

    public static RefreshToken reconstituir(UUID id, UUID usuarioId, String tokenHash, Instant expiraEm, boolean revogado) {
        return new RefreshToken(id, usuarioId, tokenHash, expiraEm, revogado);
    }

    public boolean estaValido(Instant agora) {
        return !revogado && agora.isBefore(expiraEm);
    }

    public void revogar() {
        this.revogado = true;
    }

    public UUID getId() {
        return id;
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
