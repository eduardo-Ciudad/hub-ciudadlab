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
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "refeicao")
public class Refeicao implements Persistable<UUID> {

    private static final int TAMANHO_MAXIMO_NOME = 50;

    @Id
    private UUID id;
    private UUID usuarioId;
    private String nome;
    private LocalTime horario;
    private boolean ativa;
    private Instant criadoEm;

    @Transient
    private boolean novo;

    protected Refeicao() {
    }

    private Refeicao(UUID id, UUID usuarioId, String nome, LocalTime horario, boolean ativa, Instant criadoEm,
                     boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.nome = nome;
        this.horario = horario;
        this.ativa = ativa;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.novo = novo;
    }

    public static Refeicao nova(UUID usuarioId, String nome, LocalTime horario, Instant agora) {
        return new Refeicao(UUID.randomUUID(), usuarioId, normalizarNome(nome), horario, true, agora, true);
    }

    public static Refeicao reconstituir(UUID id, UUID usuarioId, String nome, LocalTime horario, boolean ativa,
                                        Instant criadoEm) {
        return new Refeicao(id, usuarioId, nome, horario, ativa, criadoEm, false);
    }

    public static String normalizarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RefeicaoInvalidaException("Nome é obrigatório");
        }
        String limpo = nome.strip();
        if (limpo.length() > TAMANHO_MAXIMO_NOME) {
            throw new RefeicaoInvalidaException("Nome deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres");
        }
        return limpo;
    }

    public void editar(String nome, LocalTime horario) {
        this.nome = normalizarNome(nome);
        this.horario = horario;
    }

    public void ativar() {
        this.ativa = true;
    }

    public void desativar() {
        this.ativa = false;
    }

    public boolean pertenceA(UUID usuarioId) {
        return this.usuarioId.equals(usuarioId);
    }

    public boolean temNome(String outroNome) {
        return nome.equalsIgnoreCase(outroNome);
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

    public String getNome() {
        return nome;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
