package br.com.ciudadlab.hub.modules.treino.domain.model;

import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEditavelException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Entity
@Table(name = "exercicio")
public class Exercicio implements Persistable<UUID> {

    private static final int TAMANHO_MAXIMO_NOME = 100;

    @Id
    private UUID id;
    private UUID usuarioId;
    private String codigoCatalogo;
    private String nome;
    private String nomePt;

    @Enumerated(EnumType.STRING)
    private GrupoMuscular grupoMuscular;

    @Enumerated(EnumType.STRING)
    private Equipamento equipamento;

    @Enumerated(EnumType.STRING)
    private CategoriaExercicio categoria;

    private String imagemInicio;
    private String imagemFim;

    @Column(columnDefinition = "text")
    private String instrucoes;

    private boolean ativo;
    private Instant criadoEm;

    @Transient
    private boolean novo;

    protected Exercicio() {
    }

    private Exercicio(UUID id, UUID usuarioId, String codigoCatalogo, String nome, String nomePt,
                      GrupoMuscular grupoMuscular, Equipamento equipamento, CategoriaExercicio categoria,
                      String imagemInicio, String imagemFim, String instrucoes, boolean ativo, Instant criadoEm,
                      boolean novo) {
        if ((usuarioId == null) == (codigoCatalogo == null)) {
            throw new IllegalArgumentException("Exercício deve ser do catálogo ou de um usuário");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = usuarioId;
        this.codigoCatalogo = codigoCatalogo;
        this.nome = nome;
        this.nomePt = nomePt;
        this.grupoMuscular = grupoMuscular;
        this.equipamento = equipamento;
        this.categoria = Objects.requireNonNull(categoria, "categoria");
        this.imagemInicio = imagemInicio;
        this.imagemFim = imagemFim;
        this.instrucoes = instrucoes;
        this.ativo = ativo;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.novo = novo;
    }

    public static Exercicio proprio(UUID usuarioId, String nome, GrupoMuscular grupoMuscular, Equipamento equipamento,
                                    Instant agora) {
        Objects.requireNonNull(usuarioId, "usuarioId");
        return new Exercicio(UUID.randomUUID(), usuarioId, null, normalizarNome(nome), null,
                exigirGrupo(grupoMuscular), equipamento, CategoriaExercicio.FORCA, null, null, null, true, agora,
                true);
    }

    public static Exercicio reconstituirProprio(UUID id, UUID usuarioId, String nome, GrupoMuscular grupoMuscular,
                                                Equipamento equipamento, boolean ativo, Instant criadoEm) {
        Objects.requireNonNull(usuarioId, "usuarioId");
        return new Exercicio(id, usuarioId, null, nome, null, grupoMuscular, equipamento, CategoriaExercicio.FORCA,
                null, null, null, ativo, criadoEm, false);
    }

    public static Exercicio reconstituirCatalogo(UUID id, String codigoCatalogo, String nome, String nomePt,
                                                 GrupoMuscular grupoMuscular, Equipamento equipamento,
                                                 CategoriaExercicio categoria, String imagemInicio, String imagemFim,
                                                 String instrucoes, Instant criadoEm) {
        Objects.requireNonNull(codigoCatalogo, "codigoCatalogo");
        return new Exercicio(id, null, codigoCatalogo, nome, nomePt, grupoMuscular, equipamento, categoria,
                imagemInicio, imagemFim, instrucoes, true, criadoEm, false);
    }

    public static String normalizarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ExercicioInvalidoException("Nome é obrigatório");
        }
        String limpo = nome.strip();
        if (limpo.length() > TAMANHO_MAXIMO_NOME) {
            throw new ExercicioInvalidoException("Nome deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres");
        }
        return limpo;
    }

    private static GrupoMuscular exigirGrupo(GrupoMuscular grupoMuscular) {
        if (grupoMuscular == null) {
            throw new ExercicioInvalidoException("Grupo muscular é obrigatório");
        }
        return grupoMuscular;
    }

    public void editar(String nome, GrupoMuscular grupoMuscular, Equipamento equipamento) {
        exigirProprio();
        this.nome = normalizarNome(nome);
        this.grupoMuscular = exigirGrupo(grupoMuscular);
        this.equipamento = equipamento;
    }

    public void desativar() {
        exigirProprio();
        this.ativo = false;
    }

    private void exigirProprio() {
        if (isCatalogo()) {
            throw new ExercicioNaoEditavelException();
        }
    }

    public boolean isCatalogo() {
        return usuarioId == null;
    }

    public boolean visivelPara(UUID usuarioId) {
        return ativo && (isCatalogo() || this.usuarioId.equals(usuarioId));
    }

    public boolean temNome(String outroNome) {
        return nome.equalsIgnoreCase(outroNome);
    }

    public String nomeExibicao() {
        return nomePt == null || nomePt.isBlank() ? nome : nomePt;
    }

    public List<String> imagens() {
        return Stream.of(imagemInicio, imagemFim).filter(Objects::nonNull).toList();
    }

    public List<String> passosInstrucao() {
        if (instrucoes == null || instrucoes.isBlank()) {
            return List.of();
        }
        return Arrays.stream(instrucoes.split("\\R")).map(String::strip).filter(passo -> !passo.isEmpty()).toList();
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

    public String getCodigoCatalogo() {
        return codigoCatalogo;
    }

    public String getNome() {
        return nome;
    }

    public String getNomePt() {
        return nomePt;
    }

    public GrupoMuscular getGrupoMuscular() {
        return grupoMuscular;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public CategoriaExercicio getCategoria() {
        return categoria;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
