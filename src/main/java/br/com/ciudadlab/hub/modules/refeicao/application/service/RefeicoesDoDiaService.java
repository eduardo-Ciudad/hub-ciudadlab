package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicaoDoDia;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicoesDoDiaUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RegistroRefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Transactional(readOnly = true)
public class RefeicoesDoDiaService implements RefeicoesDoDiaUseCase {

    private final RefeicaoRepositoryPort refeicaoRepository;
    private final RegistroRefeicaoRepositoryPort registroRepository;
    private final Clock clock;

    public RefeicoesDoDiaService(RefeicaoRepositoryPort refeicaoRepository,
                                 RegistroRefeicaoRepositoryPort registroRepository,
                                 Clock clock) {
        this.refeicaoRepository = refeicaoRepository;
        this.registroRepository = registroRepository;
        this.clock = clock;
    }

    @Override
    public List<RefeicaoDoDia> executar(UUID usuarioId, LocalDate data) {
        LocalDate dia = data != null ? data : RefeicaoDoUsuario.hoje(clock);
        List<Refeicao> ativas = refeicaoRepository.listarAtivasPorUsuario(usuarioId);

        if (ativas.isEmpty()) {
            return List.of();
        }

        Set<UUID> registradas = registroRepository.refeicoesRegistradasEm(ativas.stream().map(Refeicao::getId).toList(), dia);

        return ativas.stream()
                .map(refeicao -> new RefeicaoDoDia(refeicao.getId(), refeicao.getNome(), refeicao.getHorario(),
                        registradas.contains(refeicao.getId())))
                .toList();
    }
}
