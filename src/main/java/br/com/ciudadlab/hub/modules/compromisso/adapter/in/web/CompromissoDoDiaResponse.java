package br.com.ciudadlab.hub.modules.compromisso.adapter.in.web;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDoDia;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;
import java.util.UUID;

public record CompromissoDoDiaResponse(UUID id, String titulo, Categoria categoria,
                                       @JsonFormat(pattern = "HH:mm") LocalTime horario, boolean concluido) {

    static CompromissoDoDiaResponse de(CompromissoDoDia doDia) {
        return new CompromissoDoDiaResponse(doDia.id(), doDia.titulo(), doDia.categoria(), doDia.horario(),
                doDia.concluido());
    }
}
