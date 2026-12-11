package br.com.ciudadlab.hub.modules.auth.domain.model;

import br.com.ciudadlab.hub.modules.auth.domain.exception.NomeInvalidoException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Usuario {

    private static final int TAMANHO_MAXIMO_NOME = 100;

    private final UUID id;
    private final String nome;
    private final Email email;
    private final String senhaHash;
    private final Instant criadoEm;

    private Usuario(UUID id, String nome, Email email, String senhaHash, Instant criadoEm) {
        this.id = Objects.requireNonNull(id, "id");
        this.nome = nome;
        this.email = Objects.requireNonNull(email, "email");
        this.senhaHash = Objects.requireNonNull(senhaHash, "senhaHash");
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
    }

    public static Usuario novo(String nome, Email email, String senhaHash, Instant agora) {
        return new Usuario(UUID.randomUUID(), validarNome(nome), email, senhaHash, agora);
    }

    public static Usuario reconstituir(UUID id, String nome, Email email, String senhaHash, Instant criadoEm) {
        return new Usuario(id, nome, email, senhaHash, criadoEm);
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

    public UUID getId() {
        return id;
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
