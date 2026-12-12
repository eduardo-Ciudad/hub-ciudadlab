package br.com.ciudadlab.hub.modules.compromisso.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class CompromissoPersistenceAdapter implements CompromissoRepositoryPort {

    private final CompromissoJpaRepository repository;

    public CompromissoPersistenceAdapter(CompromissoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Compromisso salvar(Compromisso compromisso) {
        return repository.save(compromisso);
    }

    @Override
    public Optional<Compromisso> buscarPorId(UUID id) {
        return repository.findById(id);
    }

    @Override
    public void excluir(Compromisso compromisso) {
        repository.delete(compromisso);
    }

    @Override
    public List<Compromisso> listarPorUsuario(UUID usuarioId) {
        return repository.findByUsuarioIdOrderByHorarioAscTituloAsc(usuarioId);
    }

    @Override
    public List<Compromisso> listarAtivosPorUsuario(UUID usuarioId) {
        return repository.findByUsuarioIdAndAtivoTrueOrderByHorarioAscTituloAsc(usuarioId);
    }
}
