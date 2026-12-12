package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record CompromissoDetalhe(UUID id, String titulo, Categoria categoria, List<DayOfWeek> dias, LocalTime horario,
                                 boolean notificar, boolean ativo) {

    public static CompromissoDetalhe de(Compromisso compromisso) {
        return new CompromissoDetalhe(compromisso.getId(), compromisso.getTitulo(), compromisso.getCategoria(),
                compromisso.getDiasDaSemana().emOrdem(), compromisso.getHorario(), compromisso.isNotificar(),
                compromisso.isAtivo());
    }
}
