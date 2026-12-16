package br.com.ciudadlab.hub.modules.treino.domain.model;

import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoInvalidaException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "ficha_treino")
public class FichaTreino implements Persistable<UUID> {

    public static final int MAXIMO_EXERCICIOS = 30;
    private static final int TAMANHO_MAXIMO_TITULO = 60;
    private static final int TAMANHO_MAXIMO_DESCRICAO = 280;

    @Id
    private UUID id;
    private UUID usuarioId;
    private String letra;
    private String titulo;
    private String descricao;
    private boolean ativa;
    private Instant criadoEm;
    private Instant atualizadoEm;

    @ElementCollection
    @CollectionTable(name = "ficha_treino_exercicio", joinColumns = @JoinColumn(name = "ficha_id"))
    @OrderBy("ordem ASC")
    private List<ItemFicha> itens = new ArrayList<>();

    @Transient
    private boolean novo;

    protected FichaTreino() {
    }

    private FichaTreino(UUID id, UUID usuarioId, String letra, String titulo, String descricao, boolean ativa,
                        List<ItemFicha> itens, Instant criadoEm, Instant atualizadoEm, boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.letra = letra;
        this.titulo = titulo;
        this.descricao = descricao;
        this.ativa = ativa;
        this.itens = new ArrayList<>(itens);
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm");
        this.novo = novo;
    }

    public static FichaTreino nova(UUID usuarioId, String letra, String titulo, String descricao,
                                   List<UUID> exercicioIds, Instant agora) {
        return new FichaTreino(UUID.randomUUID(), usuarioId, normalizarLetra(letra), normalizarTitulo(titulo),
                normalizarDescricao(descricao), true, montarItens(exercicioIds), agora, agora, true);
    }

    public static FichaTreino reconstituir(UUID id, UUID usuarioId, String letra, String titulo, String descricao,
                                           boolean ativa, List<UUID> exercicioIds, Instant criadoEm,
                                           Instant atualizadoEm) {
        return new FichaTreino(id, usuarioId, letra, titulo, descricao, ativa, montarItens(exercicioIds), criadoEm,
                atualizadoEm, false);
    }

    public static String normalizarLetra(String letra) {
        String limpa = letra == null ? "" : letra.strip().toUpperCase(Locale.ROOT);
        if (limpa.length() != 1 || limpa.charAt(0) < 'A' || limpa.charAt(0) > 'Z') {
            throw new FichaTreinoInvalidaException("Letra deve ser uma única letra de A a Z");
        }
        return limpa;
    }

    private static String normalizarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new FichaTreinoInvalidaException("Título é obrigatório");
        }
        String limpo = titulo.strip();
        if (limpo.length() > TAMANHO_MAXIMO_TITULO) {
            throw new FichaTreinoInvalidaException(
                    "Título deve ter no máximo " + TAMANHO_MAXIMO_TITULO + " caracteres");
        }
        return limpo;
    }

    private static String normalizarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            return null;
        }
        String limpa = descricao.strip();
        if (limpa.length() > TAMANHO_MAXIMO_DESCRICAO) {
            throw new FichaTreinoInvalidaException(
                    "Descrição deve ter no máximo " + TAMANHO_MAXIMO_DESCRICAO + " caracteres");
        }
        return limpa;
    }

    private static List<ItemFicha> montarItens(List<UUID> exercicioIds) {
        if (exercicioIds == null || exercicioIds.isEmpty()) {
            throw new FichaTreinoInvalidaException("Selecione ao menos um exercício");
        }
        if (exercicioIds.size() > MAXIMO_EXERCICIOS) {
            throw new FichaTreinoInvalidaException(
                    "A ficha pode ter no máximo " + MAXIMO_EXERCICIOS + " exercícios");
        }
        Set<UUID> vistos = new HashSet<>();
        List<ItemFicha> itens = new ArrayList<>();
        for (UUID exercicioId : exercicioIds) {
            if (exercicioId == null) {
                throw new FichaTreinoInvalidaException("Exercício inválido na ficha");
            }
            if (!vistos.add(exercicioId)) {
                throw new FichaTreinoInvalidaException("O mesmo exercício não pode aparecer duas vezes na ficha");
            }
            itens.add(new ItemFicha((short) itens.size(), exercicioId));
        }
        return itens;
    }

    public void editar(String letra, String titulo, String descricao, List<UUID> exercicioIds, Instant agora) {
        String novaLetra = normalizarLetra(letra);
        String novoTitulo = normalizarTitulo(titulo);
        String novaDescricao = normalizarDescricao(descricao);
        List<ItemFicha> novosItens = montarItens(exercicioIds);

        this.letra = novaLetra;
        this.titulo = novoTitulo;
        this.descricao = novaDescricao;
        this.itens.clear();
        this.itens.addAll(novosItens);
        this.atualizadoEm = agora;
    }

    public void desativar(Instant agora) {
        this.ativa = false;
        this.atualizadoEm = agora;
    }

    public boolean pertenceA(UUID usuarioId) {
        return this.usuarioId.equals(usuarioId);
    }

    public boolean temLetra(String outraLetra) {
        return letra.equals(outraLetra);
    }

    public List<UUID> exercicioIds() {
        return itens.stream().map(ItemFicha::getExercicioId).toList();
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

    public String getLetra() {
        return letra;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}
