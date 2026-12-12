package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.EditarCompromissoComando;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.EditarCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.DiasDaSemana;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class EditarCompromissoService implements EditarCompromissoUseCase {

    private final CompromissoRepositoryPort compromissoRepository;

    public EditarCompromissoService(CompromissoRepositoryPort compromissoRepository) {
        this.compromissoRepository = compromissoRepository;
    }

    @Override
    public CompromissoDetalhe executar(EditarCompromissoComando comando) {
        Compromisso compromisso = CompromissoDoUsuario.buscar(compromissoRepository, comando.usuarioId(),
                comando.compromissoId());

        compromisso.editar(comando.titulo(), comando.categoria(), new DiasDaSemana(comando.dias()), comando.horario(),
                comando.notificar());

        return CompromissoDetalhe.de(compromissoRepository.salvar(compromisso));
    }
}
