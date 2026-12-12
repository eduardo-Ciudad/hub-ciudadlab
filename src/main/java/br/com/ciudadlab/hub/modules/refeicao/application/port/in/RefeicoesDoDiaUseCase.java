package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RefeicoesDoDiaUseCase {

    List<RefeicaoDoDia> executar(UUID usuarioId, LocalDate data);
}
