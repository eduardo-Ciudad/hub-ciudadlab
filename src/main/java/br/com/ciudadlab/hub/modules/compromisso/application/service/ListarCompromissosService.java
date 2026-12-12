package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ListarCompromissosUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListarCompromissosService implements ListarCompromissosUseCase {

    private final CompromissoRepositoryPort compromissoRepository;

    public ListarCompromissosService(CompromissoRepositoryPort compromissoRepository) {
        this.compromissoRepository = compromissoRepository;
    }

    @Override
    public List<CompromissoDetalhe> executar(UUID usuarioId) {
        return compromissoRepository.listarPorUsuario(usuarioId).stream().map(CompromissoDetalhe::de).toList();
    }
}
