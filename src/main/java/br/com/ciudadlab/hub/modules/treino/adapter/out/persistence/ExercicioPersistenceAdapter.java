package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FiltroExercicios;
import br.com.ciudadlab.hub.modules.treino.application.port.out.PaginaDeExercicios;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ExercicioPersistenceAdapter implements ExercicioRepositoryPort {

    private final ExercicioJpaRepository repository;

    public ExercicioPersistenceAdapter(ExercicioJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Exercicio salvar(Exercicio exercicio) {
        return repository.save(exercicio);
    }

    @Override
    public Optional<Exercicio> buscarPorId(UUID id) {
        return repository.findById(id);
    }

    @Override
    public List<Exercicio> buscarPorIds(Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return repository.findAllById(ids);
    }

    @Override
    public PaginaDeExercicios listarVisiveis(UUID usuarioId, FiltroExercicios filtro, int pagina, int tamanho) {
        Page<Exercicio> resultado = repository.findAll(ExerciciosVisiveis.para(usuarioId, filtro),
                PageRequest.of(pagina, tamanho));
        return new PaginaDeExercicios(resultado.getContent(), resultado.getTotalElements());
    }

    @Override
    public boolean existeAtivoComNome(UUID usuarioId, String nome) {
        return repository.existsByUsuarioIdAndAtivoTrueAndNomeIgnoreCase(usuarioId, nome);
    }

    @Override
    public boolean existeAtivoComNomeEmOutro(UUID usuarioId, String nome, UUID exercicioId) {
        return repository.existsByUsuarioIdAndAtivoTrueAndNomeIgnoreCaseAndIdNot(usuarioId, nome, exercicioId);
    }
}
