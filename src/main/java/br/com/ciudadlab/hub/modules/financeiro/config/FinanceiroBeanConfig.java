package br.com.ciudadlab.hub.modules.financeiro.config;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ConsultarSaldoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.EditarTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ExcluirTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ListarTransacoesUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.RegistrarTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensalUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.financeiro.application.service.ConsultarSaldoService;
import br.com.ciudadlab.hub.modules.financeiro.application.service.EditarTransacaoService;
import br.com.ciudadlab.hub.modules.financeiro.application.service.ExcluirTransacaoService;
import br.com.ciudadlab.hub.modules.financeiro.application.service.ListarTransacoesService;
import br.com.ciudadlab.hub.modules.financeiro.application.service.RegistrarTransacaoService;
import br.com.ciudadlab.hub.modules.financeiro.application.service.ResumoMensalService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class FinanceiroBeanConfig {

    @Bean
    RegistrarTransacaoUseCase registrarTransacaoUseCase(TransacaoRepositoryPort repository, Clock clock) {
        return new RegistrarTransacaoService(repository, clock);
    }

    @Bean
    EditarTransacaoUseCase editarTransacaoUseCase(TransacaoRepositoryPort repository, Clock clock) {
        return new EditarTransacaoService(repository, clock);
    }

    @Bean
    ExcluirTransacaoUseCase excluirTransacaoUseCase(TransacaoRepositoryPort repository) {
        return new ExcluirTransacaoService(repository);
    }

    @Bean
    ListarTransacoesUseCase listarTransacoesUseCase(TransacaoRepositoryPort repository, Clock clock) {
        return new ListarTransacoesService(repository, clock);
    }

    @Bean
    ConsultarSaldoUseCase consultarSaldoUseCase(TransacaoRepositoryPort repository) {
        return new ConsultarSaldoService(repository);
    }

    @Bean
    ResumoMensalUseCase resumoMensalUseCase(TransacaoRepositoryPort repository, Clock clock) {
        return new ResumoMensalService(repository, clock);
    }
}
