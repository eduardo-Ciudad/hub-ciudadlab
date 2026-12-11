package br.com.ciudadlab.hub.modules.financeiro.domain.model;

import br.com.ciudadlab.hub.modules.financeiro.domain.exception.DataInvalidaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.DescricaoInvalidaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.ValorInvalidoException;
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
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "transacao")
public class Transacao implements Persistable<UUID> {

    private static final int TAMANHO_MAXIMO_DESCRICAO = 120;
    private static final int CASAS_DECIMAIS = 2;
    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("9999999999.99");

    @Id
    private UUID id;
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    private TipoTransacao tipo;

    private BigDecimal valor;
    private String descricao;
    private LocalDate data;
    private Instant criadoEm;

    @Transient
    private boolean novo;

    protected Transacao() {
    }

    private Transacao(UUID id, UUID usuarioId, TipoTransacao tipo, BigDecimal valor, String descricao,
                      LocalDate data, Instant criadoEm, boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.valor = valor;
        this.descricao = descricao;
        this.data = data;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.novo = novo;
    }

    public static Transacao nova(UUID usuarioId, TipoTransacao tipo, BigDecimal valor, String descricao,
                                 LocalDate data, LocalDate hoje, Instant agora) {
        return new Transacao(UUID.randomUUID(), usuarioId, tipo, validarValor(valor), validarDescricao(descricao),
                validarData(data, hoje), agora, true);
    }

    public static Transacao reconstituir(UUID id, UUID usuarioId, TipoTransacao tipo, BigDecimal valor,
                                         String descricao, LocalDate data, Instant criadoEm) {
        return new Transacao(id, usuarioId, tipo, valor, descricao, data, criadoEm, false);
    }

    public void editar(TipoTransacao tipo, BigDecimal valor, String descricao, LocalDate data, LocalDate hoje) {
        BigDecimal valorValidado = validarValor(valor);
        String descricaoValidada = validarDescricao(descricao);
        LocalDate dataValidada = validarData(data, hoje);

        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.valor = valorValidado;
        this.descricao = descricaoValidada;
        this.data = dataValidada;
    }

    public boolean pertenceA(UUID usuarioId) {
        return this.usuarioId.equals(usuarioId);
    }

    private static BigDecimal validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new ValorInvalidoException("Valor deve ser maior que zero");
        }
        if (valor.stripTrailingZeros().scale() > CASAS_DECIMAIS) {
            throw new ValorInvalidoException("Valor deve ter no máximo " + CASAS_DECIMAIS + " casas decimais");
        }
        if (valor.compareTo(VALOR_MAXIMO) > 0) {
            throw new ValorInvalidoException("Valor acima do máximo permitido");
        }
        return valor.setScale(CASAS_DECIMAIS, RoundingMode.UNNECESSARY);
    }

    private static String validarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new DescricaoInvalidaException("Descrição é obrigatória");
        }
        String descricaoLimpa = descricao.strip();
        if (descricaoLimpa.length() > TAMANHO_MAXIMO_DESCRICAO) {
            throw new DescricaoInvalidaException("Descrição deve ter no máximo " + TAMANHO_MAXIMO_DESCRICAO + " caracteres");
        }
        return descricaoLimpa;
    }

    private static LocalDate validarData(LocalDate data, LocalDate hoje) {
        if (data == null) {
            throw new DataInvalidaException("Data é obrigatória");
        }
        if (data.isAfter(hoje)) {
            throw new DataInvalidaException("Data não pode ser futura");
        }
        return data;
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

    public TipoTransacao getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getData() {
        return data;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
