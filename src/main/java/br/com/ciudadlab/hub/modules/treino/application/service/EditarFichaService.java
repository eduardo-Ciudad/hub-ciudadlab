package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarFichaComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarFichaUseCase;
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
public class EditarFichaService implements EditarFichaUseCase {

    private final FichaTreinoRepositoryPort fichaRepository;
    private final ExercicioRepositoryPort exercicioRepository;
    private final Clock clock;

    public EditarFichaService(FichaTreinoRepositoryPort fichaRepository, ExercicioRepositoryPort exercicioRepository,
                              Clock clock) {
        this.fichaRepository = fichaRepository;
        this.exercicioRepository = exercicioRepository;
        this.clock = clock;
    }

    @Override
    public FichaDetalhe executar(EditarFichaComando comando) {
        FichaTreino ficha = FichaDoUsuario.buscar(fichaRepository, comando.usuarioId(), comando.fichaId());
        String letra = FichaTreino.normalizarLetra(comando.letra());

        if (!ficha.temLetra(letra)
                && fichaRepository.existeAtivaComLetraEmOutra(comando.usuarioId(), letra, ficha.getId())) {
            throw new LetraDeFichaEmUsoException(letra);
        }

        ficha.editar(letra, comando.titulo(), comando.descricao(), comando.exercicioIds(), clock.instant());

        Map<UUID, Exercicio> exercicios = ExerciciosDaFicha.carregar(exercicioRepository, ficha.exercicioIds());
        ExerciciosDaFicha.exigirDisponiveis(comando.usuarioId(), ficha.exercicioIds(), exercicios);

        return ExerciciosDaFicha.detalhar(fichaRepository.salvar(ficha), comando.usuarioId(), exercicios);
    }
}
