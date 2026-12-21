package br.com.ciudadlab.hub.modules.anotacao.config;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AlterarConclusaoAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.CriarAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.EditarAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.ExcluirAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.ListarAnotacoesUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.anotacao.application.service.AlterarConclusaoAnotacaoService;
import br.com.ciudadlab.hub.modules.anotacao.application.service.CriarAnotacaoService;
import br.com.ciudadlab.hub.modules.anotacao.application.service.EditarAnotacaoService;
import br.com.ciudadlab.hub.modules.anotacao.application.service.ExcluirAnotacaoService;
import br.com.ciudadlab.hub.modules.anotacao.application.service.ListarAnotacoesService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AnotacaoBeanConfig {

    @Bean
    CriarAnotacaoUseCase criarAnotacaoUseCase(AnotacaoRepositoryPort repository, Clock clock) {
        return new CriarAnotacaoService(repository, clock);
    }

    @Bean
    EditarAnotacaoUseCase editarAnotacaoUseCase(AnotacaoRepositoryPort repository, Clock clock) {
        return new EditarAnotacaoService(repository, clock);
    }

    @Bean
    AlterarConclusaoAnotacaoUseCase alterarConclusaoAnotacaoUseCase(AnotacaoRepositoryPort repository, Clock clock) {
        return new AlterarConclusaoAnotacaoService(repository, clock);
    }

    @Bean
    ExcluirAnotacaoUseCase excluirAnotacaoUseCase(AnotacaoRepositoryPort repository) {
        return new ExcluirAnotacaoService(repository);
    }

    @Bean
    ListarAnotacoesUseCase listarAnotacoesUseCase(AnotacaoRepositoryPort repository) {
        return new ListarAnotacoesService(repository);
    }
}
