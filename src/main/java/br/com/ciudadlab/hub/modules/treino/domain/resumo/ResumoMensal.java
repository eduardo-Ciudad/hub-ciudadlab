package br.com.ciudadlab.hub.modules.treino.domain.resumo;

import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public record ResumoMensal(YearMonth mes, int treinos, long duracaoTotalSegundos, int series, BigDecimal volumeKg,
                           Comparacao comparacao, List<LocalDate> diasComTreino, List<VolumePorGrupo> porGrupo,
                           List<ResumoDeExercicio> exercicios, List<Recorde> recordes) {

    public record Comparacao(int treinos, BigDecimal volumeKg) {
    }

    public record VolumePorGrupo(GrupoMuscular grupoMuscular, int series, BigDecimal volumeKg) {
    }

    public record ResumoDeExercicio(UUID exercicioId, int vezes, BigDecimal cargaMaximaKg,
                                    BigDecimal forcaEstimadaKg, BigDecimal variacaoForcaKg, boolean recorde) {
    }

    public record Recorde(UUID exercicioId, BigDecimal forcaEstimadaKg, BigDecimal anteriorKg) {
    }
}
