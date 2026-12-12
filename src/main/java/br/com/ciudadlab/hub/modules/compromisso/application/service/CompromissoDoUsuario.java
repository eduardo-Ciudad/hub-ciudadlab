package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.CompromissoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.shared.time.Fuso;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

final class CompromissoDoUsuario {

    private CompromissoDoUsuario() {
    }

    static Compromisso buscar(CompromissoRepositoryPort repository, UUID usuarioId, UUID compromissoId) {
        return repository.buscarPorId(compromissoId)
                .filter(compromisso -> compromisso.pertenceA(usuarioId))
                .orElseThrow(CompromissoNaoEncontradoException::new);
    }

    static LocalDate hoje(Clock clock) {
        return LocalDate.now(clock.withZone(Fuso.SAO_PAULO));
    }
}
