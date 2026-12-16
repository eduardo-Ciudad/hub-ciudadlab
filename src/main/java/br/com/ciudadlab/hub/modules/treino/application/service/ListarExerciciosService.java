package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarExerciciosConsulta;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarExerciciosUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.PaginaExercicios;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FiltroExercicios;
import br.com.ciudadlab.hub.modules.treino.application.port.out.PaginaDeExercicios;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioInvalidoException;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class ListarExerciciosService implements ListarExerciciosUseCase {

    static final int TAMANHO_MAXIMO = 100;

    private final ExercicioRepositoryPort exercicioRepository;

    public ListarExerciciosService(ExercicioRepositoryPort exercicioRepository) {
        this.exercicioRepository = exercicioRepository;
    }

    @Override
    public PaginaExercicios executar(ListarExerciciosConsulta consulta) {
        if (consulta.pagina() < 0) {
            throw new ExercicioInvalidoException("Página não pode ser negativa");
        }
        if (consulta.tamanho() < 1 || consulta.tamanho() > TAMANHO_MAXIMO) {
            throw new ExercicioInvalidoException("Tamanho deve ser entre 1 e " + TAMANHO_MAXIMO);
        }

        var filtro = new FiltroExercicios(consulta.busca(), consulta.grupoMuscular(), consulta.equipamento());
        PaginaDeExercicios pagina = exercicioRepository.listarVisiveis(consulta.usuarioId(), filtro,
                consulta.pagina(), consulta.tamanho());

        return new PaginaExercicios(pagina.itens().stream().map(ExercicioDetalhe::de).toList(), consulta.pagina(),
                consulta.tamanho(), pagina.total());
    }
}
