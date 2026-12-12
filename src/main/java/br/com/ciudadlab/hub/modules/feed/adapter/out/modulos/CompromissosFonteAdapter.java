package br.com.ciudadlab.hub.modules.feed.adapter.out.modulos;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissosDoDiaUseCase;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissosFonte;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class CompromissosFonteAdapter implements CompromissosFonte {

    private final CompromissosDoDiaUseCase compromissosDoDia;

    public CompromissosFonteAdapter(CompromissosDoDiaUseCase compromissosDoDia) {
        this.compromissosDoDia = compromissosDoDia;
    }

    @Override
    public List<CompromissoDoFeed> doDia(UUID usuarioId, LocalDate data) {
        return compromissosDoDia.executar(usuarioId, data).stream()
                .map(compromisso -> new CompromissoDoFeed(compromisso.id(), compromisso.titulo(),
                        compromisso.categoria().name(), compromisso.horario(), compromisso.concluido()))
                .toList();
    }
}
