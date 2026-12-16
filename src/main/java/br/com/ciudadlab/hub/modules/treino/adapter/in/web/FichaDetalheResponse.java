package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ItemFichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.util.List;
import java.util.UUID;

public record FichaDetalheResponse(UUID id, String letra, String titulo, String descricao,
                                   List<Item> exercicios) {

    public record Item(UUID id, String nome, GrupoMuscular grupoMuscular, Equipamento equipamento, String imagem,
                       boolean ativo) {

        static Item de(ItemFichaDetalhe item, UrlsDeImagem urls) {
            return new Item(item.exercicioId(), item.nome(), item.grupoMuscular(), item.equipamento(),
                    urls.completar(item.imagem()), item.ativo());
        }
    }

    static FichaDetalheResponse de(FichaDetalhe detalhe, UrlsDeImagem urls) {
        return new FichaDetalheResponse(detalhe.id(), detalhe.letra(), detalhe.titulo(), detalhe.descricao(),
                detalhe.exercicios().stream().map(item -> Item.de(item, urls)).toList());
    }
}
