package br.com.ciudadlab.hub.modules.compromisso.application.port.out;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompromissoRepositoryPort {

    Compromisso salvar(Compromisso compromisso);

    Optional<Compromisso> buscarPorId(UUID id);

    void excluir(Compromisso compromisso);

    List<Compromisso> listarPorUsuario(UUID usuarioId);

    List<Compromisso> listarAtivosPorUsuario(UUID usuarioId);
}
