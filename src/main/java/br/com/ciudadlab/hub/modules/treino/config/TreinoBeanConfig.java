package br.com.ciudadlab.hub.modules.treino.config;

import br.com.ciudadlab.hub.modules.treino.adapter.in.web.UrlsDeImagem;
import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarTreinoRealizadoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EvolucaoDeExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExcluirExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExcluirFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarExerciciosUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarFichasUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.RegistrarTreinoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ResumoMensalDeTreinoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoTreinoDaFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.RegistroDeSessaoPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.service.BuscarExercicioService;
import br.com.ciudadlab.hub.modules.treino.application.service.BuscarFichaService;
import br.com.ciudadlab.hub.modules.treino.application.service.BuscarTreinoRealizadoService;
import br.com.ciudadlab.hub.modules.treino.application.service.CriarExercicioService;
import br.com.ciudadlab.hub.modules.treino.application.service.CriarFichaService;
import br.com.ciudadlab.hub.modules.treino.application.service.EditarExercicioService;
import br.com.ciudadlab.hub.modules.treino.application.service.EditarFichaService;
import br.com.ciudadlab.hub.modules.treino.application.service.EvolucaoDeExercicioService;
import br.com.ciudadlab.hub.modules.treino.application.service.ExcluirExercicioService;
import br.com.ciudadlab.hub.modules.treino.application.service.ExcluirFichaService;
import br.com.ciudadlab.hub.modules.treino.application.service.ListarExerciciosService;
import br.com.ciudadlab.hub.modules.treino.application.service.ListarFichasService;
import br.com.ciudadlab.hub.modules.treino.application.service.RegistrarTreinoService;
import br.com.ciudadlab.hub.modules.treino.application.service.ResumoMensalDeTreinoService;
import br.com.ciudadlab.hub.modules.treino.application.service.UltimoTreinoDaFichaService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(ExercicioProperties.class)
public class TreinoBeanConfig {

    @Bean
    UrlsDeImagem urlsDeImagem(ExercicioProperties properties) {
        return new UrlsDeImagem(properties.imagensBaseUrl());
    }

    @Bean
    ListarExerciciosUseCase listarExerciciosUseCase(ExercicioRepositoryPort repository) {
        return new ListarExerciciosService(repository);
    }

    @Bean
    BuscarExercicioUseCase buscarExercicioUseCase(ExercicioRepositoryPort repository) {
        return new BuscarExercicioService(repository);
    }

    @Bean
    CriarExercicioUseCase criarExercicioUseCase(ExercicioRepositoryPort repository, Clock clock) {
        return new CriarExercicioService(repository, clock);
    }

    @Bean
    EditarExercicioUseCase editarExercicioUseCase(ExercicioRepositoryPort repository) {
        return new EditarExercicioService(repository);
    }

    @Bean
    ExcluirExercicioUseCase excluirExercicioUseCase(ExercicioRepositoryPort repository) {
        return new ExcluirExercicioService(repository);
    }

    @Bean
    ListarFichasUseCase listarFichasUseCase(FichaTreinoRepositoryPort fichaRepository,
                                            ExercicioRepositoryPort exercicioRepository) {
        return new ListarFichasService(fichaRepository, exercicioRepository);
    }

    @Bean
    BuscarFichaUseCase buscarFichaUseCase(FichaTreinoRepositoryPort fichaRepository,
                                          ExercicioRepositoryPort exercicioRepository) {
        return new BuscarFichaService(fichaRepository, exercicioRepository);
    }

    @Bean
    CriarFichaUseCase criarFichaUseCase(FichaTreinoRepositoryPort fichaRepository,
                                        ExercicioRepositoryPort exercicioRepository, Clock clock) {
        return new CriarFichaService(fichaRepository, exercicioRepository, clock);
    }

    @Bean
    EditarFichaUseCase editarFichaUseCase(FichaTreinoRepositoryPort fichaRepository,
                                          ExercicioRepositoryPort exercicioRepository, Clock clock) {
        return new EditarFichaService(fichaRepository, exercicioRepository, clock);
    }

    @Bean
    ExcluirFichaUseCase excluirFichaUseCase(FichaTreinoRepositoryPort fichaRepository, Clock clock) {
        return new ExcluirFichaService(fichaRepository, clock);
    }

    @Bean
    RegistrarTreinoUseCase registrarTreinoUseCase(TreinoRealizadoRepositoryPort treinoRepository,
                                                  FichaTreinoRepositoryPort fichaRepository,
                                                  ExercicioRepositoryPort exercicioRepository,
                                                  RegistroDeSessaoPort registroDeSessao,
                                                  Clock clock) {
        return new RegistrarTreinoService(treinoRepository, fichaRepository, exercicioRepository, registroDeSessao,
                clock);
    }

    @Bean
    BuscarTreinoRealizadoUseCase buscarTreinoRealizadoUseCase(TreinoRealizadoRepositoryPort treinoRepository,
                                                              ExercicioRepositoryPort exercicioRepository,
                                                              RegistroDeSessaoPort registroDeSessao) {
        return new BuscarTreinoRealizadoService(treinoRepository, exercicioRepository, registroDeSessao);
    }

    @Bean
    UltimoTreinoDaFichaUseCase ultimoTreinoDaFichaUseCase(FichaTreinoRepositoryPort fichaRepository,
                                                          ExercicioRepositoryPort exercicioRepository,
                                                          TreinoRealizadoRepositoryPort treinoRepository) {
        return new UltimoTreinoDaFichaService(fichaRepository, exercicioRepository, treinoRepository);
    }

    @Bean
    ResumoMensalDeTreinoUseCase resumoMensalDeTreinoUseCase(TreinoRealizadoRepositoryPort treinoRepository,
                                                            ExercicioRepositoryPort exercicioRepository,
                                                            Clock clock) {
        return new ResumoMensalDeTreinoService(treinoRepository, exercicioRepository, clock);
    }

    @Bean
    EvolucaoDeExercicioUseCase evolucaoDeExercicioUseCase(TreinoRealizadoRepositoryPort treinoRepository,
                                                          ExercicioRepositoryPort exercicioRepository,
                                                          Clock clock) {
        return new EvolucaoDeExercicioService(treinoRepository, exercicioRepository, clock);
    }
}
