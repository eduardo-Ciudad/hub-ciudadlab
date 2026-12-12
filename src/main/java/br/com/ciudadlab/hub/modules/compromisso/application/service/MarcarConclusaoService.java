package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.MarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.ConclusaoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.ConclusaoCompromisso;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Transactional
public class MarcarConclusaoService implements MarcarConclusaoUseCase {

    private final CompromissoRepositoryPort compromissoRepository;
    private final ConclusaoRepositoryPort conclusaoRepository;
    private final Clock clock;

    public MarcarConclusaoService(CompromissoRepositoryPort compromissoRepository,
                                  ConclusaoRepositoryPort conclusaoRepository,
                                  Clock clock) {
        this.compromissoRepository = compromissoRepository;
        this.conclusaoRepository = conclusaoRepository;
        this.clock = clock;
    }

    @Override
    public void executar(UUID usuarioId, UUID compromissoId, LocalDate data) {
        Compromisso compromisso = CompromissoDoUsuario.buscar(compromissoRepository, usuarioId, compromissoId);

        if (data != null && conclusaoRepository.buscar(compromisso.getId(), data).isPresent()) {
            return;
        }

        conclusaoRepository.salvar(ConclusaoCompromisso.registrar(compromisso, data, CompromissoDoUsuario.hoje(clock),
                clock.instant()));
    }
}
