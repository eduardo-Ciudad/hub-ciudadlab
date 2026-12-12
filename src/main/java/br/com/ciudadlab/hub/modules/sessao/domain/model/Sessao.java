package br.com.ciudadlab.hub.modules.sessao.domain.model;

import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoInvalidaException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "sessao")
public class Sessao implements Persistable<UUID> {

    private static final Duration DURACAO_MAXIMA = Duration.ofHours(12);
    private static final Duration TOLERANCIA_RELOGIO = Duration.ofMinutes(1);
    private static final BigDecimal DISTANCIA_MAXIMA_KM = new BigDecimal("300");
    private static final int TAMANHO_MAXIMO_TITULO = 100;
    private static final int TAMANHO_MAXIMO_OBSERVACAO = 500;

    @Id
    private UUID id;
    private UUID usuarioId;
    private UUID compromissoId;

    @Enumerated(EnumType.STRING)
    private TipoSessao tipo;

    private String titulo;
    private Instant inicio;
    private Instant fim;
    private int duracaoSegundos;
    private BigDecimal distanciaKm;
    private String observacao;
    private Instant criadoEm;

    @Transient
    private boolean novo;

    protected Sessao() {
    }

    private Sessao(UUID id, UUID usuarioId, UUID compromissoId, TipoSessao tipo, String titulo, Instant inicio,
                   Instant fim, int duracaoSegundos, BigDecimal distanciaKm, String observacao, Instant criadoEm,
                   boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.compromissoId = compromissoId;
        this.tipo = tipo;
        this.titulo = titulo;
        this.inicio = inicio;
        this.fim = fim;
        this.duracaoSegundos = duracaoSegundos;
        this.distanciaKm = distanciaKm;
        this.observacao = observacao;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.novo = novo;
    }

    public static Sessao registrar(UUID id, UUID usuarioId, UUID compromissoId, TipoSessao tipo, String titulo,
                                   Instant inicio, Instant fim, Integer duracaoSegundos, BigDecimal distanciaKm,
                                   String observacao, Instant agora) {
        if (tipo == null) {
            throw new SessaoInvalidaException("Tipo da sessão é obrigatório");
        }
        validarPeriodo(inicio, fim, agora);
        int duracao = validarDuracao(duracaoSegundos, inicio, fim);

        return new Sessao(id, usuarioId, compromissoId, tipo, validarTitulo(titulo), inicio, fim, duracao,
                validarDistancia(distanciaKm, tipo), validarObservacao(observacao), agora, true);
    }

    public static Sessao reconstituir(UUID id, UUID usuarioId, UUID compromissoId, TipoSessao tipo, String titulo,
                                      Instant inicio, Instant fim, int duracaoSegundos, BigDecimal distanciaKm,
                                      String observacao, Instant criadoEm) {
        return new Sessao(id, usuarioId, compromissoId, tipo, titulo, inicio, fim, duracaoSegundos, distanciaKm,
                observacao, criadoEm, false);
    }

    public void editar(String titulo, String observacao, BigDecimal distanciaKm) {
        String tituloValidado = validarTitulo(titulo);
        String observacaoValidada = validarObservacao(observacao);
        BigDecimal distanciaValidada = validarDistancia(distanciaKm, tipo);

        this.titulo = tituloValidado;
        this.observacao = observacaoValidada;
        this.distanciaKm = distanciaValidada;
    }

    public boolean pertenceA(UUID usuarioId) {
        return this.usuarioId.equals(usuarioId);
    }

    public Modulo getModulo() {
        return tipo.modulo();
    }

    private static void validarPeriodo(Instant inicio, Instant fim, Instant agora) {
        if (inicio == null || fim == null) {
            throw new SessaoInvalidaException("Início e fim são obrigatórios");
        }
        if (!fim.isAfter(inicio)) {
            throw new SessaoInvalidaException("O fim deve ser depois do início");
        }
        if (Duration.between(inicio, fim).compareTo(DURACAO_MAXIMA) > 0) {
            throw new SessaoInvalidaException("A sessão não pode passar de 12 horas");
        }
        if (fim.isAfter(agora.plus(TOLERANCIA_RELOGIO))) {
            throw new SessaoInvalidaException("O fim da sessão não pode estar no futuro");
        }
    }

    private static int validarDuracao(Integer duracaoSegundos, Instant inicio, Instant fim) {
        long periodo = Duration.between(inicio, fim).getSeconds();
        if (duracaoSegundos == null) {
            if (periodo <= 0) {
                throw new SessaoInvalidaException("A duração deve ser maior que zero");
            }
            return (int) periodo;
        }
        if (duracaoSegundos <= 0) {
            throw new SessaoInvalidaException("A duração deve ser maior que zero");
        }
        if (duracaoSegundos > periodo) {
            throw new SessaoInvalidaException("A duração ativa não pode ser maior que o período da sessão");
        }
        return duracaoSegundos;
    }

    private static BigDecimal validarDistancia(BigDecimal distanciaKm, TipoSessao tipo) {
        if (distanciaKm == null) {
            return null;
        }
        if (!tipo.aceitaDistancia()) {
            throw new SessaoInvalidaException("Distância só pode ser informada em corridas");
        }
        if (distanciaKm.signum() <= 0) {
            throw new SessaoInvalidaException("A distância deve ser maior que zero");
        }
        if (distanciaKm.compareTo(DISTANCIA_MAXIMA_KM) > 0) {
            throw new SessaoInvalidaException("A distância não pode passar de 300 km");
        }
        if (distanciaKm.stripTrailingZeros().scale() > 2) {
            throw new SessaoInvalidaException("A distância deve ter no máximo 2 casas decimais");
        }
        return distanciaKm.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static String validarTitulo(String titulo) {
        return textoOpcional(titulo, TAMANHO_MAXIMO_TITULO, "O título deve ter no máximo 100 caracteres");
    }

    private static String validarObservacao(String observacao) {
        return textoOpcional(observacao, TAMANHO_MAXIMO_OBSERVACAO, "A observação deve ter no máximo 500 caracteres");
    }

    private static String textoOpcional(String texto, int tamanhoMaximo, String mensagem) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpo = texto.strip();
        if (limpo.length() > tamanhoMaximo) {
            throw new SessaoInvalidaException(mensagem);
        }
        return limpo;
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

    public UUID getCompromissoId() {
        return compromissoId;
    }

    public TipoSessao getTipo() {
        return tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public Instant getInicio() {
        return inicio;
    }

    public Instant getFim() {
        return fim;
    }

    public int getDuracaoSegundos() {
        return duracaoSegundos;
    }

    public BigDecimal getDistanciaKm() {
        return distanciaKm;
    }

    public String getObservacao() {
        return observacao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
