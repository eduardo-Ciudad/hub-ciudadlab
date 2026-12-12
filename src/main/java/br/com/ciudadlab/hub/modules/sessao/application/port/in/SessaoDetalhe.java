package br.com.ciudadlab.hub.modules.sessao.application.port.in;

import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SessaoDetalhe(UUID id, UUID compromissoId, TipoSessao tipo, Modulo modulo, String titulo, Instant inicio,
                            Instant fim, int duracaoSegundos, BigDecimal distanciaKm, String observacao) {

    public static SessaoDetalhe de(Sessao sessao) {
        return new SessaoDetalhe(sessao.getId(), sessao.getCompromissoId(), sessao.getTipo(), sessao.getModulo(),
                sessao.getTitulo(), sessao.getInicio(), sessao.getFim(), sessao.getDuracaoSegundos(),
                sessao.getDistanciaKm(), sessao.getObservacao());
    }
}
