package br.com.ciudadlab.hub.modules.sessao.application.port.in;

import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RegistrarSessaoComando(UUID id, UUID usuarioId, UUID compromissoId, TipoSessao tipo, String titulo,
                                     Instant inicio, Instant fim, Integer duracaoSegundos, BigDecimal distanciaKm,
                                     String observacao) {
}
