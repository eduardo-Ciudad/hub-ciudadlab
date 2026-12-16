package br.com.ciudadlab.hub.modules.treino.domain.resumo;

import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.Comparacao;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.Recorde;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.ResumoDeExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.VolumePorGrupo;
import br.com.ciudadlab.hub.shared.time.Fuso;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ResumoMensalDeTreino {

    private ResumoMensalDeTreino() {
    }

    public static ResumoMensal calcular(YearMonth mes, List<SerieDoHistorico> doMes,
                                        List<SerieDoHistorico> doMesAnterior,
                                        Map<UUID, BigDecimal> melhorForcaAntesDoMes,
                                        Map<UUID, GrupoMuscular> grupos) {
        int treinos = treinos(doMes);
        BigDecimal volume = volume(doMes);
        Comparacao comparacao = new Comparacao(treinos - treinos(doMesAnterior),
                volume.subtract(volume(doMesAnterior)));

        Map<UUID, List<SerieDoHistorico>> anteriorPorExercicio = porExercicio(doMesAnterior);
        List<ResumoDeExercicio> exercicios = new ArrayList<>();
        List<Recorde> recordes = new ArrayList<>();
        porExercicio(doMes).forEach((exercicioId, series) -> {
            BigDecimal forca = melhorForca(series).orElse(null);
            BigDecimal forcaAnterior = melhorForca(anteriorPorExercicio.getOrDefault(exercicioId, List.of()))
                    .orElse(null);
            BigDecimal melhorAntes = melhorForcaAntesDoMes.get(exercicioId);
            boolean recorde = forca != null && melhorAntes != null && forca.compareTo(melhorAntes) > 0;

            exercicios.add(new ResumoDeExercicio(exercicioId, treinos(series), cargaMaxima(series).orElse(null),
                    forca, forca != null && forcaAnterior != null ? forca.subtract(forcaAnterior) : null, recorde));
            if (recorde) {
                recordes.add(new Recorde(exercicioId, forca, melhorAntes));
            }
        });

        exercicios.sort(Comparator.comparingInt(ResumoDeExercicio::vezes).reversed()
                .thenComparing(ResumoDeExercicio::forcaEstimadaKg, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(resumo -> resumo.exercicioId().toString()));
        recordes.sort(Comparator.comparing((Recorde recorde) -> recorde.forcaEstimadaKg()
                        .subtract(recorde.anteriorKg())).reversed()
                .thenComparing(recorde -> recorde.exercicioId().toString()));

        return new ResumoMensal(mes, treinos, duracaoTotal(doMes), doMes.size(), volume, comparacao,
                diasComTreino(doMes), porGrupo(doMes, grupos), List.copyOf(exercicios), List.copyOf(recordes));
    }

    public static List<PontoDeEvolucao> evolucao(YearMonth ultimoMes, int meses, List<SerieDoHistorico> series) {
        Map<YearMonth, List<SerieDoHistorico>> porMes = series.stream()
                .collect(Collectors.groupingBy(serie -> YearMonth.from(serie.inicio().atZone(Fuso.SAO_PAULO))));

        List<PontoDeEvolucao> pontos = new ArrayList<>();
        for (YearMonth mes = ultimoMes.minusMonths(meses - 1L); !mes.isAfter(ultimoMes); mes = mes.plusMonths(1)) {
            List<SerieDoHistorico> doMes = porMes.getOrDefault(mes, List.of());
            pontos.add(new PontoDeEvolucao(mes, treinos(doMes), cargaMaxima(doMes).orElse(null),
                    melhorForca(doMes).orElse(null), volume(doMes)));
        }
        return List.copyOf(pontos);
    }

    private static int treinos(Collection<SerieDoHistorico> series) {
        return (int) series.stream().map(SerieDoHistorico::sessaoId).distinct().count();
    }

    private static long duracaoTotal(List<SerieDoHistorico> series) {
        return series.stream()
                .collect(Collectors.toMap(SerieDoHistorico::sessaoId, SerieDoHistorico::duracaoSegundos,
                        (primeira, segunda) -> primeira))
                .values().stream().mapToLong(Integer::longValue).sum();
    }

    private static BigDecimal volume(Collection<SerieDoHistorico> series) {
        return series.stream().map(SerieDoHistorico::volumeKg).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static Optional<BigDecimal> cargaMaxima(Collection<SerieDoHistorico> series) {
        return series.stream().map(SerieDoHistorico::cargaKg).filter(Objects::nonNull).max(Comparator.naturalOrder());
    }

    private static Optional<BigDecimal> melhorForca(Collection<SerieDoHistorico> series) {
        return series.stream()
                .map(serie -> ForcaEstimada.de(serie.repeticoes(), serie.cargaKg()))
                .flatMap(Optional::stream)
                .max(Comparator.naturalOrder());
    }

    private static Map<UUID, List<SerieDoHistorico>> porExercicio(List<SerieDoHistorico> series) {
        return series.stream().collect(Collectors.groupingBy(SerieDoHistorico::exercicioId, LinkedHashMap::new,
                Collectors.toList()));
    }

    private static List<LocalDate> diasComTreino(List<SerieDoHistorico> series) {
        return series.stream()
                .map(serie -> LocalDate.ofInstant(serie.inicio(), Fuso.SAO_PAULO))
                .distinct()
                .sorted()
                .toList();
    }

    private static List<VolumePorGrupo> porGrupo(List<SerieDoHistorico> series, Map<UUID, GrupoMuscular> grupos) {
        Map<GrupoMuscular, List<SerieDoHistorico>> porGrupo = new EnumMap<>(GrupoMuscular.class);
        for (SerieDoHistorico serie : series) {
            GrupoMuscular grupo = grupos.get(serie.exercicioId());
            if (grupo != null) {
                porGrupo.computeIfAbsent(grupo, chave -> new ArrayList<>()).add(serie);
            }
        }
        return porGrupo.entrySet().stream()
                .map(entrada -> new VolumePorGrupo(entrada.getKey(), entrada.getValue().size(),
                        volume(entrada.getValue())))
                .sorted(Comparator.comparing(VolumePorGrupo::volumeKg).reversed()
                        .thenComparing(Comparator.comparingInt(VolumePorGrupo::series).reversed())
                        .thenComparing(VolumePorGrupo::grupoMuscular))
                .toList();
    }
}
