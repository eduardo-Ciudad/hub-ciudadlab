package br.com.ciudadlab.hub.modules.treino.domain.resumo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public final class ForcaEstimada {

    public static final int REPETICOES_MAXIMAS = 12;
    private static final BigDecimal TRINTA = BigDecimal.valueOf(30);

    private ForcaEstimada() {
    }

    public static Optional<BigDecimal> de(int repeticoes, BigDecimal cargaKg) {
        if (cargaKg == null || cargaKg.signum() <= 0 || repeticoes < 1 || repeticoes > REPETICOES_MAXIMAS) {
            return Optional.empty();
        }
        return Optional.of(cargaKg.multiply(BigDecimal.valueOf(30L + repeticoes)).divide(TRINTA, 1,
                RoundingMode.HALF_UP));
    }
}
