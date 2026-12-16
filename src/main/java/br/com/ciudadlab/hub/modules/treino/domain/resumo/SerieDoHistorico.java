package br.com.ciudadlab.hub.modules.treino.domain.resumo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SerieDoHistorico(UUID sessaoId, Instant inicio, int duracaoSegundos, UUID exercicioId, int repeticoes,
                               BigDecimal cargaKg) {

    public BigDecimal volumeKg() {
        return cargaKg == null ? BigDecimal.ZERO : cargaKg.multiply(BigDecimal.valueOf(repeticoes));
    }
}
