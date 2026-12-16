package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.List;
import java.util.UUID;

public interface ListarFichasUseCase {

    List<FichaResumo> executar(UUID usuarioId);
}
