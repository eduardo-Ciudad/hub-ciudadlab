package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.AlterarStatusCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
public class AlterarStatusCompromissoService implements AlterarStatusCompromissoUseCase {

    private final CompromissoRepositoryPort compromissoRepository;

    public AlterarStatusCompromissoService(CompromissoRepositoryPort compromissoRepository) {
        this.compromissoRepository = compromissoRepository;
    }

    @Override
    public CompromissoDetalhe executar(UUID usuarioId, UUID compromissoId, boolean ativo) {
        Compromisso compromisso = CompromissoDoUsuario.buscar(compromissoRepository, usuarioId, compromissoId);

        if (ativo) {
            compromisso.ativar();
        } else {
            compromisso.desativar();
        }

        return CompromissoDetalhe.de(compromissoRepository.salvar(compromisso));
    }
}
