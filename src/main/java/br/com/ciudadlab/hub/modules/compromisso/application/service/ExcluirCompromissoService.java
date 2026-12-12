package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ExcluirCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
public class ExcluirCompromissoService implements ExcluirCompromissoUseCase {

    private final CompromissoRepositoryPort compromissoRepository;

    public ExcluirCompromissoService(CompromissoRepositoryPort compromissoRepository) {
        this.compromissoRepository = compromissoRepository;
    }

    @Override
    public void executar(UUID usuarioId, UUID compromissoId) {
        compromissoRepository.excluir(CompromissoDoUsuario.buscar(compromissoRepository, usuarioId, compromissoId));
    }
}
