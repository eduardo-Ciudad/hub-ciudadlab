package br.com.ciudadlab.hub.modules.sessao.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public record EditarSessaoComando(UUID usuarioId, UUID sessaoId, String titulo, String observacao,
                                  BigDecimal distanciaKm) {
}
