package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

import java.util.UUID;

public interface ConsultarSaldoUseCase {

    SaldoAtual executar(UUID usuarioId);
}
