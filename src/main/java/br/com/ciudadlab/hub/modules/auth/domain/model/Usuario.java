package br.com.ciudadlab.hub.modules.auth.domain.model;

import br.com.ciudadlab.hub.modules.auth.domain.exception.NomeInvalidoException;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "usuario")
public class Usuario implements Persistable<UUID> {

    private static final int TAMANHO_MAXIMO_NOME = 100;

    @Id
    private UUID id;
    private String nome;
    private Email email;
    private String senhaHash;
    private Instant criadoEm;

    @Transient
    private boolean novo;

    protected Usuario() {
    }

    private Usuario(UUID id, String nome, Email email, String senhaHash, Instant criadoEm, boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.nome = nome;
        this.email = Objects.requireNonNull(email, "email");
        this.senhaHash = Objects.requireNonNull(senhaHash, "senhaHash");
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.novo = novo;
    }

    public static Usuario novo(String nome, Email email, String senhaHash, Instant agora) {
        return new Usuario(UUID.randomUUID(), validarNome(nome), email, senhaHash, agora, true);
    }

    public static Usuario reconstituir(UUID id, String nome, Email email, String senhaHash, Instant criadoEm) {
        return new Usuario(id, nome, email, senhaHash, criadoEm, false);
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new NomeInvalidoException("Nome é obrigatório");
        }
        String nomeLimpo = nome.strip();
        if (nomeLimpo.length() > TAMANHO_MAXIMO_NOME) {
            throw new NomeInvalidoException("Nome deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres");
        }
        return nomeLimpo;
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

    public String getNome() {
        return nome;
    }

    public Email getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
