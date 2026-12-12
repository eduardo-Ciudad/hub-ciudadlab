package br.com.ciudadlab.hub.modules.sessao.application.port.out;

import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;

import java.math.BigDecimal;

public record TotalPorTipo(TipoSessao tipo, long quantidade, long segundos, BigDecimal distanciaKm) {
}
