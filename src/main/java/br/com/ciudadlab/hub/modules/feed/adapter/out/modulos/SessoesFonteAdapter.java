package br.com.ciudadlab.hub.modules.feed.adapter.out.modulos;

import br.com.ciudadlab.hub.modules.feed.application.port.out.SessaoDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.SessoesFonte;
import br.com.ciudadlab.hub.modules.feed.domain.model.TipoAtividade;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ListarSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.shared.time.Fuso;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Component
public class SessoesFonteAdapter implements SessoesFonte {

    private final ListarSessoesUseCase listarSessoes;

    public SessoesFonteAdapter(ListarSessoesUseCase listarSessoes) {
        this.listarSessoes = listarSessoes;
    }

    @Override
    public List<SessaoDoFeed> doDia(UUID usuarioId, LocalDate data) {
        return listarSessoes.executar(usuarioId, YearMonth.from(data), null).stream()
                .filter(sessao -> LocalDate.ofInstant(sessao.inicio(), Fuso.SAO_PAULO).equals(data))
                .map(this::converter)
                .toList();
    }

    private SessaoDoFeed converter(SessaoDetalhe sessao) {
        TipoAtividade tipo = sessao.modulo() == Modulo.FITNESS ? TipoAtividade.FITNESS : TipoAtividade.ESTUDO;
        return new SessaoDoFeed(tipo, sessao.duracaoSegundos());
    }
}
