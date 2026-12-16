package br.com.ciudadlab.hub.modules.treino.domain.model;

import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoInvalidoException;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "treino_realizado")
public class TreinoRealizado implements Persistable<UUID> {

    public static final int MAXIMO_EXERCICIOS = 30;
    public static final int MAXIMO_SERIES_POR_EXERCICIO = 20;
    private static final int REPETICOES_MAXIMAS = 100;
    private static final BigDecimal CARGA_MAXIMA = new BigDecimal("1000");

    @Id
    private UUID sessaoId;
    private UUID usuarioId;
    private UUID fichaId;
    private String fichaLetra;
    private String fichaTitulo;
    private Instant criadoEm;

    @ElementCollection
    @CollectionTable(name = "serie_realizada", joinColumns = @JoinColumn(name = "sessao_id"))
    @OrderBy("ordemExercicio ASC, numero ASC")
    private List<SerieRealizada> series = new ArrayList<>();

    @Transient
    private boolean novo;

    protected TreinoRealizado() {
    }

    private TreinoRealizado(UUID sessaoId, UUID usuarioId, FichaDoTreino ficha, List<SerieRealizada> series,
                            Instant criadoEm, boolean novo) {
        this.sessaoId = Objects.requireNonNull(sessaoId, "sessaoId");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        if (ficha != null) {
            this.fichaId = ficha.id();
            this.fichaLetra = ficha.letra();
            this.fichaTitulo = ficha.titulo();
        }
        this.series = new ArrayList<>(series);
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.novo = novo;
    }

    public static TreinoRealizado registrar(UUID sessaoId, UUID usuarioId, FichaDoTreino ficha,
                                            List<ExercicioExecutado> exercicios, Instant agora) {
        return new TreinoRealizado(sessaoId, usuarioId, ficha, montarSeries(exercicios), agora, true);
    }

    private static List<SerieRealizada> montarSeries(List<ExercicioExecutado> exercicios) {
        if (exercicios == null || exercicios.isEmpty()) {
            throw new TreinoInvalidoException("Registre ao menos um exercício");
        }
        if (exercicios.size() > MAXIMO_EXERCICIOS) {
            throw new TreinoInvalidoException("O treino pode ter no máximo " + MAXIMO_EXERCICIOS + " exercícios");
        }

        Set<UUID> vistos = new HashSet<>();
        List<SerieRealizada> series = new ArrayList<>();
        short ordem = 0;
        for (ExercicioExecutado exercicio : exercicios) {
            if (exercicio == null || exercicio.exercicioId() == null) {
                throw new TreinoInvalidoException("Exercício inválido no treino");
            }
            if (!vistos.add(exercicio.exercicioId())) {
                throw new TreinoInvalidoException("O mesmo exercício não pode aparecer duas vezes no treino");
            }
            List<SerieExecutada> executadas = exercicio.series();
            if (executadas == null || executadas.isEmpty()) {
                throw new TreinoInvalidoException("Cada exercício precisa de ao menos uma série");
            }
            if (executadas.size() > MAXIMO_SERIES_POR_EXERCICIO) {
                throw new TreinoInvalidoException(
                        "Um exercício pode ter no máximo " + MAXIMO_SERIES_POR_EXERCICIO + " séries");
            }
            short numero = 1;
            for (SerieExecutada serie : executadas) {
                if (serie == null) {
                    throw new TreinoInvalidoException("Série inválida no treino");
                }
                series.add(new SerieRealizada(exercicio.exercicioId(), ordem, numero,
                        validarRepeticoes(serie.repeticoes()), validarCarga(serie.cargaKg())));
                numero++;
            }
            ordem++;
        }
        return series;
    }

    private static short validarRepeticoes(Integer repeticoes) {
        if (repeticoes == null || repeticoes < 1 || repeticoes > REPETICOES_MAXIMAS) {
            throw new TreinoInvalidoException("Repetições devem ser entre 1 e " + REPETICOES_MAXIMAS);
        }
        return repeticoes.shortValue();
    }

    private static BigDecimal validarCarga(BigDecimal cargaKg) {
        if (cargaKg == null) {
            return null;
        }
        if (cargaKg.signum() < 0 || cargaKg.compareTo(CARGA_MAXIMA) > 0) {
            throw new TreinoInvalidoException("Carga deve ser entre 0 e 1000 kg");
        }
        if (cargaKg.stripTrailingZeros().scale() > 2) {
            throw new TreinoInvalidoException("Carga pode ter no máximo 2 casas decimais");
        }
        return cargaKg.setScale(2);
    }

    public List<UUID> exercicioIds() {
        return series.stream().map(SerieRealizada::getExercicioId).distinct().toList();
    }

    public List<SerieRealizada> seriesDe(UUID exercicioId) {
        return series.stream().filter(serie -> serie.getExercicioId().equals(exercicioId)).toList();
    }

    public BigDecimal volumeKg() {
        return series.stream().map(SerieRealizada::volumeKg).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean pertenceA(UUID usuarioId) {
        return this.usuarioId.equals(usuarioId);
    }

    @PostLoad
    @PostPersist
    void marcarComoPersistido() {
        this.novo = false;
    }

    @Override
    public UUID getId() {
        return sessaoId;
    }

    @Override
    public boolean isNew() {
        return novo;
    }

    public UUID getSessaoId() {
        return sessaoId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public UUID getFichaId() {
        return fichaId;
    }

    public String getFichaLetra() {
        return fichaLetra;
    }

    public String getFichaTitulo() {
        return fichaTitulo;
    }

    public List<SerieRealizada> getSeries() {
        return List.copyOf(series);
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
