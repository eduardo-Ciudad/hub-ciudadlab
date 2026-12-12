package br.com.ciudadlab.hub.modules.sessao.config;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.EditarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ExcluirSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ListarSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.CompromissoVinculoPort;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.application.service.EditarSessaoService;
import br.com.ciudadlab.hub.modules.sessao.application.service.ExcluirSessaoService;
import br.com.ciudadlab.hub.modules.sessao.application.service.ListarSessoesService;
import br.com.ciudadlab.hub.modules.sessao.application.service.RegistrarSessaoService;
import br.com.ciudadlab.hub.modules.sessao.application.service.ResumoSessoesService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class SessaoBeanConfig {

    @Bean
    RegistrarSessaoUseCase registrarSessaoUseCase(SessaoRepositoryPort repository,
                                                  CompromissoVinculoPort compromissoVinculo,
                                                  Clock clock) {
        return new RegistrarSessaoService(repository, compromissoVinculo, clock);
    }

    @Bean
    EditarSessaoUseCase editarSessaoUseCase(SessaoRepositoryPort repository) {
        return new EditarSessaoService(repository);
    }

    @Bean
    ExcluirSessaoUseCase excluirSessaoUseCase(SessaoRepositoryPort repository) {
        return new ExcluirSessaoService(repository);
    }

    @Bean
    ListarSessoesUseCase listarSessoesUseCase(SessaoRepositoryPort repository, Clock clock) {
        return new ListarSessoesService(repository, clock);
    }

    @Bean
    ResumoSessoesUseCase resumoSessoesUseCase(SessaoRepositoryPort repository, Clock clock) {
        return new ResumoSessoesService(repository, clock);
    }
}
