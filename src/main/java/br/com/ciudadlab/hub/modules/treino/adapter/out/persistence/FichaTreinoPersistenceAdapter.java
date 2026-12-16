package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class FichaTreinoPersistenceAdapter implements FichaTreinoRepositoryPort {

    private final FichaTreinoJpaRepository repository;

    public FichaTreinoPersistenceAdapter(FichaTreinoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public FichaTreino salvar(FichaTreino ficha) {
        return repository.save(ficha);
    }

    @Override
    public Optional<FichaTreino> buscarPorId(UUID id) {
        return repository.findById(id);
    }

    @Override
    public List<FichaTreino> listarAtivasPorUsuario(UUID usuarioId) {
        return repository.findByUsuarioIdAndAtivaTrueOrderByLetraAsc(usuarioId);
    }

    @Override
    public boolean existeAtivaComLetra(UUID usuarioId, String letra) {
        return repository.existsByUsuarioIdAndLetraAndAtivaTrue(usuarioId, letra);
    }

    @Override
    public boolean existeAtivaComLetraEmOutra(UUID usuarioId, String letra, UUID fichaId) {
        return repository.existsByUsuarioIdAndLetraAndAtivaTrueAndIdNot(usuarioId, letra, fichaId);
    }
}
