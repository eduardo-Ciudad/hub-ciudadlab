package br.com.ciudadlab.hub.modules.anotacao.domain.model;

import br.com.ciudadlab.hub.modules.anotacao.domain.exception.AnotacaoInvalidaException;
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
@Table(name = "anotacao")
public class Anotacao implements Persistable<UUID> {

    private static final int TAMANHO_MAXIMO_TEXTO = 1000;
    private static final Duration TOLERANCIA_RELOGIO = Duration.ofMinutes(1);

    @Id
    private UUID id;
    private UUID usuarioId;
    private String texto;
    private Instant lembrarEm;
    private Instant concluidaEm;
    private Instant criadoEm;
    private Instant atualizadoEm;

    @Transient
    private boolean novo;

    protected Anotacao() {
    }

    private Anotacao(UUID id, UUID usuarioId, String texto, Instant lembrarEm, Instant concluidaEm,
                     Instant criadoEm, Instant atualizadoEm, boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.texto = texto;
        this.lembrarEm = lembrarEm;
        this.concluidaEm = concluidaEm;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm");
        this.novo = novo;
    }

    public static Anotacao nova(UUID usuarioId, String texto, Instant lembrarEm, Instant agora) {
        String limpo = normalizarTexto(texto);
        validarLembrete(lembrarEm, agora);
        return new Anotacao(UUID.randomUUID(), usuarioId, limpo, lembrarEm, null, agora, agora, true);
    }

    public static Anotacao reconstituir(UUID id, UUID usuarioId, String texto, Instant lembrarEm,
                                        Instant concluidaEm, Instant criadoEm, Instant atualizadoEm) {
        return new Anotacao(id, usuarioId, texto, lembrarEm, concluidaEm, criadoEm, atualizadoEm, false);
    }

    public void editar(String texto, Instant lembrarEm, Instant agora) {
        String limpo = normalizarTexto(texto);
        if (!Objects.equals(this.lembrarEm, lembrarEm)) {
            validarLembrete(lembrarEm, agora);
        }
        this.texto = limpo;
        this.lembrarEm = lembrarEm;
        this.atualizadoEm = agora;
    }

    public void concluir(Instant agora) {
        if (estaConcluida()) {
            return;
        }
        this.concluidaEm = agora;
        this.atualizadoEm = agora;
    }

    public void reabrir(Instant agora) {
        if (!estaConcluida()) {
            return;
        }
        this.concluidaEm = null;
        this.atualizadoEm = agora;
    }

    public boolean estaConcluida() {
        return concluidaEm != null;
    }

    public boolean pertenceA(UUID usuarioId) {
        return this.usuarioId.equals(usuarioId);
    }

    private static String normalizarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new AnotacaoInvalidaException("Texto é obrigatório");
        }
        String limpo = texto.strip();
        if (limpo.length() > TAMANHO_MAXIMO_TEXTO) {
            throw new AnotacaoInvalidaException("Texto deve ter no máximo " + TAMANHO_MAXIMO_TEXTO + " caracteres");
        }
        return limpo;
    }

    private static void validarLembrete(Instant lembrarEm, Instant agora) {
        if (lembrarEm != null && lembrarEm.isBefore(agora.minus(TOLERANCIA_RELOGIO))) {
            throw new AnotacaoInvalidaException("O lembrete não pode estar no passado");
        }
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

    public String getTexto() {
        return texto;
    }

    public Instant getLembrarEm() {
        return lembrarEm;
    }

    public Instant getConcluidaEm() {
        return concluidaEm;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}
