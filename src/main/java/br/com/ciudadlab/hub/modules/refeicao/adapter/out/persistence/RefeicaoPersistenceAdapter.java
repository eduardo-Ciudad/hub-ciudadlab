package br.com.ciudadlab.hub.modules.refeicao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RefeicaoPersistenceAdapter implements RefeicaoRepositoryPort {

    private final RefeicaoJpaRepository repository;

    public RefeicaoPersistenceAdapter(RefeicaoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Refeicao salvar(Refeicao refeicao) {
        return repository.save(refeicao);
    }

    @Override
    public Optional<Refeicao> buscarPorId(UUID id) {
        return repository.findById(id);
    }

    @Override
    public void excluir(Refeicao refeicao) {
        repository.delete(refeicao);
    }

    @Override
    public List<Refeicao> listarPorUsuario(UUID usuarioId) {
        return repository.findByUsuarioIdOrderByHorarioAscNomeAsc(usuarioId);
    }

    @Override
    public List<Refeicao> listarAtivasPorUsuario(UUID usuarioId) {
        return repository.findByUsuarioIdAndAtivaTrueOrderByHorarioAscNomeAsc(usuarioId);
    }

    @Override
    public boolean existeComNome(UUID usuarioId, String nome) {
        return repository.existsByUsuarioIdAndNomeIgnoreCase(usuarioId, nome);
    }

    @Override
    public boolean existeComNomeEmOutra(UUID usuarioId, String nome, UUID refeicaoId) {
        return repository.existsByUsuarioIdAndNomeIgnoreCaseAndIdNot(usuarioId, nome, refeicaoId);
    }
}
