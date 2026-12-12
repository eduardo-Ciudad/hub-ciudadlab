package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.ListarSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListarSessoesService implements ListarSessoesUseCase {

    private final SessaoRepositoryPort sessaoRepository;
    private final Clock clock;

    public ListarSessoesService(SessaoRepositoryPort sessaoRepository, Clock clock) {
        this.sessaoRepository = sessaoRepository;
        this.clock = clock;
    }

    @Override
    public List<SessaoDetalhe> executar(UUID usuarioId, YearMonth mes, Modulo modulo) {
        PeriodoDoMes periodo = PeriodoDoMes.de(mes, clock);

        return sessaoRepository.listarPorPeriodo(usuarioId, periodo.de(), periodo.ate(), TipoSessao.doModulo(modulo))
                .stream()
                .map(SessaoDetalhe::de)
                .toList();
    }
}
