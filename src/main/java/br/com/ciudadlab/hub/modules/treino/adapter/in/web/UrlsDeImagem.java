package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import java.util.List;
import java.util.Objects;

public class UrlsDeImagem {

    private final String base;

    public UrlsDeImagem(String base) {
        Objects.requireNonNull(base, "base");
        this.base = base.endsWith("/") ? base : base + "/";
    }

    public String completar(String caminho) {
        return caminho == null ? null : completar(List.of(caminho)).getFirst();
    }

    public List<String> completar(List<String> caminhos) {
        return caminhos.stream()
                .map(caminho -> caminho.startsWith("/") ? caminho.substring(1) : caminho)
                .map(caminho -> base + caminho)
                .toList();
    }
}
