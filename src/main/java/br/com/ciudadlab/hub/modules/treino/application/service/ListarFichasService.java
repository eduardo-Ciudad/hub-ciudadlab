package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaResumo;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarFichasUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional(readOnly = true)
public class ListarFichasService implements ListarFichasUseCase {

    private final FichaTreinoRepositoryPort fichaRepository;
    private final ExercicioRepositoryPort exercicioRepository;

    public ListarFichasService(FichaTreinoRepositoryPort fichaRepository,
                               ExercicioRepositoryPort exercicioRepository) {
        this.fichaRepository = fichaRepository;
        this.exercicioRepository = exercicioRepository;
    }

    @Override
    public List<FichaResumo> executar(UUID usuarioId) {
        List<FichaTreino> fichas = fichaRepository.listarAtivasPorUsuario(usuarioId);
        Set<UUID> todosOsExercicios = fichas.stream()
                .flatMap(ficha -> ficha.exercicioIds().stream())
                .collect(Collectors.toSet());
        Map<UUID, Exercicio> exercicios = ExerciciosDaFicha.carregar(exercicioRepository, todosOsExercicios);

        return fichas.stream().map(ficha -> ExerciciosDaFicha.resumir(ficha, exercicios)).toList();
    }
}
