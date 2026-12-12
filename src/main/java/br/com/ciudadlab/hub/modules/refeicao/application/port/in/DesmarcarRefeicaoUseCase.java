package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface DesmarcarRefeicaoUseCase {

    void executar(UUID usuarioId, UUID refeicaoId, LocalDate data);
}
