package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface CompromissosDoDiaUseCase {

    List<CompromissoDoDia> executar(UUID usuarioId, LocalDate data);
}
