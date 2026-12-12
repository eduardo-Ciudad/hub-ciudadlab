package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;

import java.time.LocalTime;
import java.util.UUID;

public record RefeicaoDetalhe(UUID id, String nome, LocalTime horario, boolean ativa) {

    public static RefeicaoDetalhe de(Refeicao refeicao) {
        return new RefeicaoDetalhe(refeicao.getId(), refeicao.getNome(), refeicao.getHorario(), refeicao.isAtiva());
    }
}
