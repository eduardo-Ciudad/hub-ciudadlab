package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface DesmarcarConclusaoUseCase {

    void executar(UUID usuarioId, UUID compromissoId, LocalDate data);
}
