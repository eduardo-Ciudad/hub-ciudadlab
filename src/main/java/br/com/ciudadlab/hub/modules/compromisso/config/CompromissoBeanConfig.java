package br.com.ciudadlab.hub.modules.compromisso.config;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.AlterarStatusCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissosDoDiaUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CriarCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.DesmarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.EditarCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ExcluirCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ListarCompromissosUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.MarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.ConclusaoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.application.service.AlterarStatusCompromissoService;
import br.com.ciudadlab.hub.modules.compromisso.application.service.CompromissosDoDiaService;
import br.com.ciudadlab.hub.modules.compromisso.application.service.CriarCompromissoService;
import br.com.ciudadlab.hub.modules.compromisso.application.service.DesmarcarConclusaoService;
import br.com.ciudadlab.hub.modules.compromisso.application.service.EditarCompromissoService;
import br.com.ciudadlab.hub.modules.compromisso.application.service.ExcluirCompromissoService;
import br.com.ciudadlab.hub.modules.compromisso.application.service.ListarCompromissosService;
import br.com.ciudadlab.hub.modules.compromisso.application.service.MarcarConclusaoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class CompromissoBeanConfig {

    @Bean
    CriarCompromissoUseCase criarCompromissoUseCase(CompromissoRepositoryPort repository, Clock clock) {
        return new CriarCompromissoService(repository, clock);
    }

    @Bean
    EditarCompromissoUseCase editarCompromissoUseCase(CompromissoRepositoryPort repository) {
        return new EditarCompromissoService(repository);
    }

    @Bean
    AlterarStatusCompromissoUseCase alterarStatusCompromissoUseCase(CompromissoRepositoryPort repository) {
        return new AlterarStatusCompromissoService(repository);
    }

    @Bean
    ExcluirCompromissoUseCase excluirCompromissoUseCase(CompromissoRepositoryPort repository) {
        return new ExcluirCompromissoService(repository);
    }

    @Bean
    ListarCompromissosUseCase listarCompromissosUseCase(CompromissoRepositoryPort repository) {
        return new ListarCompromissosService(repository);
    }

    @Bean
    CompromissosDoDiaUseCase compromissosDoDiaUseCase(CompromissoRepositoryPort repository,
                                                      ConclusaoRepositoryPort conclusaoRepository,
                                                      Clock clock) {
        return new CompromissosDoDiaService(repository, conclusaoRepository, clock);
    }

    @Bean
    MarcarConclusaoUseCase marcarConclusaoUseCase(CompromissoRepositoryPort repository,
                                                  ConclusaoRepositoryPort conclusaoRepository,
                                                  Clock clock) {
        return new MarcarConclusaoService(repository, conclusaoRepository, clock);
    }

    @Bean
    DesmarcarConclusaoUseCase desmarcarConclusaoUseCase(CompromissoRepositoryPort repository,
                                                        ConclusaoRepositoryPort conclusaoRepository) {
        return new DesmarcarConclusaoService(repository, conclusaoRepository);
    }
}
