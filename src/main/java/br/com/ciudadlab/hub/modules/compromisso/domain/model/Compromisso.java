package br.com.ciudadlab.hub.modules.compromisso.domain.model;

import br.com.ciudadlab.hub.modules.compromisso.domain.exception.DiasDaSemanaInvalidoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.NotificacaoSemHorarioException;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.TituloInvalidoException;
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "compromisso")
public class Compromisso implements Persistable<UUID> {

    private static final int TAMANHO_MAXIMO_TITULO = 100;

    @Id
    private UUID id;
    private UUID usuarioId;
    private String titulo;

    @Enumerated(EnumType.STRING)
    private Categoria categoria;

    @Column(name = "dias_semana")
    private DiasDaSemana diasDaSemana;

    private LocalTime horario;
    private boolean notificar;
    private boolean ativo;
    private Instant criadoEm;

    @Transient
    private boolean novo;

    protected Compromisso() {
    }

    private Compromisso(UUID id, UUID usuarioId, String titulo, Categoria categoria, DiasDaSemana diasDaSemana,
                        LocalTime horario, boolean notificar, boolean ativo, Instant criadoEm, boolean novo) {
        this.id = Objects.requireNonNull(id, "id");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.titulo = titulo;
        this.categoria = Objects.requireNonNull(categoria, "categoria");
        this.diasDaSemana = diasDaSemana;
        this.horario = horario;
        this.notificar = notificar;
        this.ativo = ativo;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.novo = novo;
    }

    public static Compromisso novo(UUID usuarioId, String titulo, Categoria categoria, DiasDaSemana diasDaSemana,
                                   LocalTime horario, boolean notificar, Instant agora) {
        validarNotificacao(horario, notificar);
        return new Compromisso(UUID.randomUUID(), usuarioId, validarTitulo(titulo), categoria,
                validarDias(diasDaSemana), horario, notificar, true, agora, true);
    }

    public static Compromisso reconstituir(UUID id, UUID usuarioId, String titulo, Categoria categoria,
                                           DiasDaSemana diasDaSemana, LocalTime horario, boolean notificar,
                                           boolean ativo, Instant criadoEm) {
        return new Compromisso(id, usuarioId, titulo, categoria, diasDaSemana, horario, notificar, ativo, criadoEm, false);
    }

    public void editar(String titulo, Categoria categoria, DiasDaSemana diasDaSemana, LocalTime horario, boolean notificar) {
        String tituloValidado = validarTitulo(titulo);
        DiasDaSemana diasValidados = validarDias(diasDaSemana);
        validarNotificacao(horario, notificar);

        this.titulo = tituloValidado;
        this.categoria = Objects.requireNonNull(categoria, "categoria");
        this.diasDaSemana = diasValidados;
        this.horario = horario;
        this.notificar = notificar;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void desativar() {
        this.ativo = false;
    }

    public boolean ocorreEm(LocalDate data) {
        return diasDaSemana.contem(data.getDayOfWeek());
    }

    public boolean pertenceA(UUID usuarioId) {
        return this.usuarioId.equals(usuarioId);
    }

    private static String validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new TituloInvalidoException("Título é obrigatório");
        }
        String tituloLimpo = titulo.strip();
        if (tituloLimpo.length() > TAMANHO_MAXIMO_TITULO) {
            throw new TituloInvalidoException("Título deve ter no máximo " + TAMANHO_MAXIMO_TITULO + " caracteres");
        }
        return tituloLimpo;
    }

    private static DiasDaSemana validarDias(DiasDaSemana diasDaSemana) {
        if (diasDaSemana == null) {
            throw new DiasDaSemanaInvalidoException("Escolha pelo menos um dia da semana");
        }
        return diasDaSemana;
    }

    private static void validarNotificacao(LocalTime horario, boolean notificar) {
        if (notificar && horario == null) {
            throw new NotificacaoSemHorarioException("Para receber notificação, informe o horário");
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

    public String getTitulo() {
        return titulo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public DiasDaSemana getDiasDaSemana() {
        return diasDaSemana;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public boolean isNotificar() {
        return notificar;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
