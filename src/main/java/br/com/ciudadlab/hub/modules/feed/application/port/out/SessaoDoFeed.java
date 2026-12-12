package br.com.ciudadlab.hub.modules.feed.application.port.out;

import br.com.ciudadlab.hub.modules.feed.domain.model.TipoAtividade;

public record SessaoDoFeed(TipoAtividade tipo, int duracaoSegundos) {
}
