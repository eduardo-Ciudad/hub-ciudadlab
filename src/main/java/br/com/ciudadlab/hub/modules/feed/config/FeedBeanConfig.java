package br.com.ciudadlab.hub.modules.feed.config;

import br.com.ciudadlab.hub.modules.feed.application.port.in.MontarFeedUseCase;
import br.com.ciudadlab.hub.modules.feed.application.port.out.CompromissosFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.PerfilFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.RefeicoesFonte;
import br.com.ciudadlab.hub.modules.feed.application.port.out.SessoesFonte;
import br.com.ciudadlab.hub.modules.feed.application.service.MontarFeedService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class FeedBeanConfig {

    @Bean
    MontarFeedUseCase montarFeedUseCase(PerfilFonte perfil, CompromissosFonte compromissos, RefeicoesFonte refeicoes,
                                        SessoesFonte sessoes, FinanceiroFonte financeiro, Clock clock) {
        return new MontarFeedService(perfil, compromissos, refeicoes, sessoes, financeiro, clock);
    }
}
