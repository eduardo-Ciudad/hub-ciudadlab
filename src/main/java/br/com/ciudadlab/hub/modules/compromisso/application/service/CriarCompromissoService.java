package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CriarCompromissoComando;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CriarCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.DiasDaSemana;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class CriarCompromissoService implements CriarCompromissoUseCase {

    private final CompromissoRepositoryPort compromissoRepository;
    private final Clock clock;

    public CriarCompromissoService(CompromissoRepositoryPort compromissoRepository, Clock clock) {
        this.compromissoRepository = compromissoRepository;
        this.clock = clock;
    }

    @Override
    public CompromissoDetalhe executar(CriarCompromissoComando comando) {
        Compromisso compromisso = Compromisso.novo(comando.usuarioId(), comando.titulo(), comando.categoria(),
                new DiasDaSemana(comando.dias()), comando.horario(), comando.notificar(), clock.instant());

        return CompromissoDetalhe.de(compromissoRepository.salvar(compromisso));
    }
}
