package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.List;

public record PaginaExercicios(List<ExercicioDetalhe> itens, int pagina, int tamanho, long total) {
}
