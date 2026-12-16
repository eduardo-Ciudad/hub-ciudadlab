package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.PaginaExercicios;

import java.util.List;

public record PaginaExerciciosResponse(List<ExercicioResponse> itens, int pagina, int tamanho, long total) {

    static PaginaExerciciosResponse de(PaginaExercicios pagina, UrlsDeImagem urls) {
        return new PaginaExerciciosResponse(
                pagina.itens().stream().map(detalhe -> ExercicioResponse.de(detalhe, urls)).toList(),
                pagina.pagina(), pagina.tamanho(), pagina.total());
    }
}
