package br.com.ciudadlab.hub.modules.feed.adapter.out.modulos;

import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicoesFonte;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicoesDoDiaUseCase;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class RefeicoesFonteAdapter implements RefeicoesFonte {

    private final RefeicoesDoDiaUseCase refeicoesDoDia;

    public RefeicoesFonteAdapter(RefeicoesDoDiaUseCase refeicoesDoDia) {
        this.refeicoesDoDia = refeicoesDoDia;
    }

    @Override
    public List<RefeicaoDoFeed> doDia(UUID usuarioId, LocalDate data) {
        return refeicoesDoDia.executar(usuarioId, data).stream()
                .map(refeicao -> new RefeicaoDoFeed(refeicao.id(), refeicao.nome(), refeicao.horario(), refeicao.comeu()))
                .toList();
    }
}
