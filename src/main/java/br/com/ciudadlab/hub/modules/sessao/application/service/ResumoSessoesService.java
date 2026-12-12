package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoPorTipo;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoSessoes;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.TotalPorTipo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ResumoSessoesService implements ResumoSessoesUseCase {

    private final SessaoRepositoryPort sessaoRepository;
    private final Clock clock;

    public ResumoSessoesService(SessaoRepositoryPort sessaoRepository, Clock clock) {
        this.sessaoRepository = sessaoRepository;
        this.clock = clock;
    }

    @Override
    public ResumoSessoes executar(UUID usuarioId, YearMonth mes, Modulo modulo) {
        PeriodoDoMes periodo = PeriodoDoMes.de(mes, clock);

        List<ResumoPorTipo> porTipo = sessaoRepository
                .totaisPorTipo(usuarioId, periodo.de(), periodo.ate(), TipoSessao.doModulo(modulo))
                .stream()
                .sorted(Comparator.comparing(TotalPorTipo::tipo))
                .map(total -> new ResumoPorTipo(total.tipo(), total.quantidade(), total.segundos(), total.distanciaKm()))
                .toList();

        long quantidade = porTipo.stream().mapToLong(ResumoPorTipo::quantidade).sum();
        long segundos = porTipo.stream().mapToLong(ResumoPorTipo::segundos).sum();

        return new ResumoSessoes(periodo.mes(), modulo, quantidade, segundos, porTipo);
    }
}
