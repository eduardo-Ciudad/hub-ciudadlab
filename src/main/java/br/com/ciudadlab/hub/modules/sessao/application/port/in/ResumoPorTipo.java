package br.com.ciudadlab.hub.modules.sessao.application.port.in;

import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;

import java.math.BigDecimal;

public record ResumoPorTipo(TipoSessao tipo, long quantidade, long segundos, BigDecimal distanciaKm) {
}
