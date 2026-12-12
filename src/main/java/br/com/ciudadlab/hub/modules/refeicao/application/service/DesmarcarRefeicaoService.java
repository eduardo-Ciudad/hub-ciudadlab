package br.com.ciudadlab.hub.modules.refeicao.application.service;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.DesmarcarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RegistroRefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.domain.model.Refeicao;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Transactional
public class DesmarcarRefeicaoService implements DesmarcarRefeicaoUseCase {

    private final RefeicaoRepositoryPort refeicaoRepository;
    private final RegistroRefeicaoRepositoryPort registroRepository;

    public DesmarcarRefeicaoService(RefeicaoRepositoryPort refeicaoRepository,
                                    RegistroRefeicaoRepositoryPort registroRepository) {
        this.refeicaoRepository = refeicaoRepository;
        this.registroRepository = registroRepository;
    }

    @Override
    public void executar(UUID usuarioId, UUID refeicaoId, LocalDate data) {
        Refeicao refeicao = RefeicaoDoUsuario.buscar(refeicaoRepository, usuarioId, refeicaoId);

        registroRepository.buscar(refeicao.getId(), data).ifPresent(registroRepository::excluir);
    }
}
