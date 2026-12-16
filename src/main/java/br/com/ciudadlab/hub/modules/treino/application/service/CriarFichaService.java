package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarFichaComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.LetraDeFichaEmUsoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;
import java.util.UUID;

@Transactional
public class CriarFichaService implements CriarFichaUseCase {

    private final FichaTreinoRepositoryPort fichaRepository;
    private final ExercicioRepositoryPort exercicioRepository;
    private final Clock clock;

    public CriarFichaService(FichaTreinoRepositoryPort fichaRepository, ExercicioRepositoryPort exercicioRepository,
                             Clock clock) {
        this.fichaRepository = fichaRepository;
        this.exercicioRepository = exercicioRepository;
        this.clock = clock;
    }

    @Override
    public FichaDetalhe executar(CriarFichaComando comando) {
        FichaTreino ficha = FichaTreino.nova(comando.usuarioId(), comando.letra(), comando.titulo(),
                comando.descricao(), comando.exercicioIds(), clock.instant());

        if (fichaRepository.existeAtivaComLetra(comando.usuarioId(), ficha.getLetra())) {
            throw new LetraDeFichaEmUsoException(ficha.getLetra());
        }

        Map<UUID, Exercicio> exercicios = ExerciciosDaFicha.carregar(exercicioRepository, ficha.exercicioIds());
        ExerciciosDaFicha.exigirDisponiveis(comando.usuarioId(), ficha.exercicioIds(), exercicios);

        return ExerciciosDaFicha.detalhar(fichaRepository.salvar(ficha), comando.usuarioId(), exercicios);
    }
}
