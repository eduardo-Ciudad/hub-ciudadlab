package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.DesmarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.ConclusaoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Transactional
public class DesmarcarConclusaoService implements DesmarcarConclusaoUseCase {

    private final CompromissoRepositoryPort compromissoRepository;
    private final ConclusaoRepositoryPort conclusaoRepository;

    public DesmarcarConclusaoService(CompromissoRepositoryPort compromissoRepository,
                                     ConclusaoRepositoryPort conclusaoRepository) {
        this.compromissoRepository = compromissoRepository;
        this.conclusaoRepository = conclusaoRepository;
    }

    @Override
    public void executar(UUID usuarioId, UUID compromissoId, LocalDate data) {
        Compromisso compromisso = CompromissoDoUsuario.buscar(compromissoRepository, usuarioId, compromissoId);

        conclusaoRepository.buscar(compromisso.getId(), data).ifPresent(conclusaoRepository::excluir);
    }
}
