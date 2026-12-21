package br.com.ciudadlab.hub.modules.anotacao.application.port.out;

import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnotacaoRepositoryPort {

    Anotacao salvar(Anotacao anotacao);

    Optional<Anotacao> buscarPorId(UUID id);

    void excluir(Anotacao anotacao);

    List<Anotacao> listarAbertas(UUID usuarioId);

    List<Anotacao> listarConcluidas(UUID usuarioId);
}
