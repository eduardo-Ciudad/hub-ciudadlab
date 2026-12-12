package br.com.ciudadlab.hub.modules.refeicao.config;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.AlterarStatusRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.CriarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.DesmarcarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.EditarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.ExcluirRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.ListarRefeicoesUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.MarcarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicoesDoDiaUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.application.port.out.RegistroRefeicaoRepositoryPort;
import br.com.ciudadlab.hub.modules.refeicao.application.service.AlterarStatusRefeicaoService;
import br.com.ciudadlab.hub.modules.refeicao.application.service.CriarRefeicaoService;
import br.com.ciudadlab.hub.modules.refeicao.application.service.DesmarcarRefeicaoService;
import br.com.ciudadlab.hub.modules.refeicao.application.service.EditarRefeicaoService;
import br.com.ciudadlab.hub.modules.refeicao.application.service.ExcluirRefeicaoService;
import br.com.ciudadlab.hub.modules.refeicao.application.service.ListarRefeicoesService;
import br.com.ciudadlab.hub.modules.refeicao.application.service.MarcarRefeicaoService;
import br.com.ciudadlab.hub.modules.refeicao.application.service.RefeicoesDoDiaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class RefeicaoBeanConfig {

    @Bean
    CriarRefeicaoUseCase criarRefeicaoUseCase(RefeicaoRepositoryPort repository, Clock clock) {
        return new CriarRefeicaoService(repository, clock);
    }

    @Bean
    EditarRefeicaoUseCase editarRefeicaoUseCase(RefeicaoRepositoryPort repository) {
        return new EditarRefeicaoService(repository);
    }

    @Bean
    AlterarStatusRefeicaoUseCase alterarStatusRefeicaoUseCase(RefeicaoRepositoryPort repository) {
        return new AlterarStatusRefeicaoService(repository);
    }

    @Bean
    ExcluirRefeicaoUseCase excluirRefeicaoUseCase(RefeicaoRepositoryPort repository) {
        return new ExcluirRefeicaoService(repository);
    }

    @Bean
    ListarRefeicoesUseCase listarRefeicoesUseCase(RefeicaoRepositoryPort repository) {
        return new ListarRefeicoesService(repository);
    }

    @Bean
    RefeicoesDoDiaUseCase refeicoesDoDiaUseCase(RefeicaoRepositoryPort repository,
                                                RegistroRefeicaoRepositoryPort registroRepository,
                                                Clock clock) {
        return new RefeicoesDoDiaService(repository, registroRepository, clock);
    }

    @Bean
    MarcarRefeicaoUseCase marcarRefeicaoUseCase(RefeicaoRepositoryPort repository,
                                                RegistroRefeicaoRepositoryPort registroRepository,
                                                Clock clock) {
        return new MarcarRefeicaoService(repository, registroRepository, clock);
    }

    @Bean
    DesmarcarRefeicaoUseCase desmarcarRefeicaoUseCase(RefeicaoRepositoryPort repository,
                                                      RegistroRefeicaoRepositoryPort registroRepository) {
        return new DesmarcarRefeicaoService(repository, registroRepository);
    }
}
