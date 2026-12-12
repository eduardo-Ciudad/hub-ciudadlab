package br.com.ciudadlab.hub.modules.refeicao.adapter.in.web;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDoDia;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;
import java.util.UUID;

public record RefeicaoDoDiaResponse(UUID id, String nome, @JsonFormat(pattern = "HH:mm") LocalTime horario, boolean comeu) {

    static RefeicaoDoDiaResponse de(RefeicaoDoDia doDia) {
        return new RefeicaoDoDiaResponse(doDia.id(), doDia.nome(), doDia.horario(), doDia.comeu());
    }
}
