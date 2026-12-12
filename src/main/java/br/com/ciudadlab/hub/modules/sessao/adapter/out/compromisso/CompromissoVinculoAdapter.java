package br.com.ciudadlab.hub.modules.sessao.adapter.out.compromisso;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ListarCompromissosUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.MarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.CompromissoVinculado;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.CompromissoVinculoPort;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

@Component
public class CompromissoVinculoAdapter implements CompromissoVinculoPort {

    private final ListarCompromissosUseCase listarCompromissos;
    private final MarcarConclusaoUseCase marcarConclusao;

    public CompromissoVinculoAdapter(ListarCompromissosUseCase listarCompromissos,
                                     MarcarConclusaoUseCase marcarConclusao) {
        this.listarCompromissos = listarCompromissos;
        this.marcarConclusao = marcarConclusao;
    }

    @Override
    public Optional<CompromissoVinculado> buscarDoUsuario(UUID usuarioId, UUID compromissoId) {
        return listarCompromissos.executar(usuarioId).stream()
                .filter(compromisso -> compromisso.id().equals(compromissoId))
                .findFirst()
                .map(this::converter);
    }

    @Override
    public void concluir(UUID usuarioId, UUID compromissoId, LocalDate data) {
        marcarConclusao.executar(usuarioId, compromissoId, data);
    }

    private CompromissoVinculado converter(CompromissoDetalhe compromisso) {
        return new CompromissoVinculado(compromisso.id(), modulo(compromisso.categoria()),
                EnumSet.copyOf(compromisso.dias()));
    }

    private Modulo modulo(Categoria categoria) {
        return switch (categoria) {
            case FITNESS -> Modulo.FITNESS;
            case ESTUDO -> Modulo.ESTUDO;
            case LEMBRETE, OUTRO -> null;
        };
    }
}
