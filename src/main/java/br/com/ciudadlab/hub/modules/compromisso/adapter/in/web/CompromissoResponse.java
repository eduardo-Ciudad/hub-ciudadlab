package br.com.ciudadlab.hub.modules.compromisso.adapter.in.web;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record CompromissoResponse(UUID id, String titulo, Categoria categoria, List<DayOfWeek> dias,
                                  @JsonFormat(pattern = "HH:mm") LocalTime horario, boolean notificar,
                                  boolean ativo) {

    static CompromissoResponse de(CompromissoDetalhe detalhe) {
        return new CompromissoResponse(detalhe.id(), detalhe.titulo(), detalhe.categoria(), detalhe.dias(),
                detalhe.horario(), detalhe.notificar(), detalhe.ativo());
    }
}
