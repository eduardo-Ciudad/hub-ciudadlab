package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.List;
import java.util.UUID;

public record FichaDetalhe(UUID id, String letra, String titulo, String descricao,
                           List<ItemFichaDetalhe> exercicios) {
}
