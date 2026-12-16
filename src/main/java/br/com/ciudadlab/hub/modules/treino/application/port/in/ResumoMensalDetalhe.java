package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.Comparacao;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.VolumePorGrupo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public record ResumoMensalDetalhe(YearMonth mes, int treinos, long duracaoTotalSegundos, int series,
                                  BigDecimal volumeKg, Comparacao comparacao, List<LocalDate> diasComTreino,
                                  List<VolumePorGrupo> porGrupo, List<Exercicio> exercicios,
                                  List<Recorde> recordes) {

    public record Exercicio(UUID exercicioId, String nome, GrupoMuscular grupoMuscular, String imagem, int vezes,
                            BigDecimal cargaMaximaKg, BigDecimal forcaEstimadaKg, BigDecimal variacaoForcaKg,
                            boolean recorde) {
    }

    public record Recorde(UUID exercicioId, String nome, BigDecimal forcaEstimadaKg, BigDecimal anteriorKg) {
    }
}
