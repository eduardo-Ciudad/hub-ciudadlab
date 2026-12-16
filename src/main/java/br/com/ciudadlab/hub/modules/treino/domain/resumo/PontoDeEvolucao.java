package br.com.ciudadlab.hub.modules.treino.domain.resumo;

import java.math.BigDecimal;
import java.time.YearMonth;

public record PontoDeEvolucao(YearMonth mes, int vezes, BigDecimal cargaMaximaKg, BigDecimal forcaEstimadaKg,
                              BigDecimal volumeKg) {
}
