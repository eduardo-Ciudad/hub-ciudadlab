package br.com.ciudadlab.hub.modules.sessao.application.port.in;

import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;

import java.time.YearMonth;
import java.util.List;

public record ResumoSessoes(YearMonth mes, Modulo modulo, long quantidade, long segundos, List<ResumoPorTipo> porTipo) {
}
