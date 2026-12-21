package br.com.ciudadlab.hub.modules.anotacao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AnotacaoPersistenceAdapter implements AnotacaoRepositoryPort {

    private final AnotacaoJpaRepository repository;

    public AnotacaoPersistenceAdapter(AnotacaoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Anotacao salvar(Anotacao anotacao) {
        return repository.save(anotacao);
    }

    @Override
    public Optional<Anotacao> buscarPorId(UUID id) {
        return repository.findById(id);
    }

    @Override
    public void excluir(Anotacao anotacao) {
        repository.delete(anotacao);
    }

    @Override
    public List<Anotacao> listarAbertas(UUID usuarioId) {
        return repository.listarAbertas(usuarioId);
    }

    @Override
    public List<Anotacao> listarConcluidas(UUID usuarioId) {
        return repository.findByUsuarioIdAndConcluidaEmIsNotNullOrderByConcluidaEmDesc(usuarioId);
    }
}
