package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDoDia;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissosDoDiaUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.ConclusaoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Transactional(readOnly = true)
public class CompromissosDoDiaService implements CompromissosDoDiaUseCase {

    private final CompromissoRepositoryPort compromissoRepository;
    private final ConclusaoRepositoryPort conclusaoRepository;
    private final Clock clock;

    public CompromissosDoDiaService(CompromissoRepositoryPort compromissoRepository,
                                    ConclusaoRepositoryPort conclusaoRepository,
                                    Clock clock) {
        this.compromissoRepository = compromissoRepository;
        this.conclusaoRepository = conclusaoRepository;
        this.clock = clock;
    }

    @Override
    public List<CompromissoDoDia> executar(UUID usuarioId, LocalDate data) {
        LocalDate dia = data != null ? data : CompromissoDoUsuario.hoje(clock);

        List<Compromisso> doDia = compromissoRepository.listarAtivosPorUsuario(usuarioId).stream()
                .filter(compromisso -> compromisso.ocorreEm(dia))
                .toList();

        if (doDia.isEmpty()) {
            return List.of();
        }

        Set<UUID> concluidos = conclusaoRepository.compromissosConcluidosEm(
                doDia.stream().map(Compromisso::getId).toList(), dia);

        return doDia.stream()
                .map(compromisso -> new CompromissoDoDia(compromisso.getId(), compromisso.getTitulo(),
                        compromisso.getCategoria(), compromisso.getHorario(), concluidos.contains(compromisso.getId())))
                .toList();
    }
}
