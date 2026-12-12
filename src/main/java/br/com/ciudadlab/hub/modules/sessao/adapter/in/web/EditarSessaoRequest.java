package br.com.ciudadlab.hub.modules.sessao.adapter.in.web;

import java.math.BigDecimal;

public record EditarSessaoRequest(String titulo, String observacao, BigDecimal distanciaKm) {
}
