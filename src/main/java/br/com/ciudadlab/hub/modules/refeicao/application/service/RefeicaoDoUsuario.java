package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import br.com.ciudadlab.hub.shared.time.Fuso;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

final class RefeicaoDoUsuario {

    private RefeicaoDoUsuario() {
    }

    static Refeicao buscar(RefeicaoRepositoryPort repository, UUID usuarioId, UUID refeicaoId) {
        return repository.buscarPorId(refeicaoId)
                .filter(refeicao -> refeicao.pertenceA(usuarioId))
                .orElseThrow(RefeicaoNaoEncontradaException::new);
    }

    static LocalDate hoje(Clock clock) {
        return LocalDate.now(clock.withZone(Fuso.SAO_PAULO));
    }
}
