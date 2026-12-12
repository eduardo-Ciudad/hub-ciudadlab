package br.com.ciudadlab.hub.modules.refeicao.adapter.in.web;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDetalhe;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;
import java.util.UUID;

public record RefeicaoResponse(UUID id, String nome, @JsonFormat(pattern = "HH:mm") LocalTime horario, boolean ativa) {

    static RefeicaoResponse de(RefeicaoDetalhe detalhe) {
        return new RefeicaoResponse(detalhe.id(), detalhe.nome(), detalhe.horario(), detalhe.ativa());
    }
}
