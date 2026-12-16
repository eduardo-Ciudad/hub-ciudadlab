package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarTreinoRealizadoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRealizadoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.RegistroDeSessaoPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.SessaoDoTreino;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class BuscarTreinoRealizadoService implements BuscarTreinoRealizadoUseCase {

    private final TreinoRealizadoRepositoryPort treinoRepository;
    private final ExercicioRepositoryPort exercicioRepository;
    private final RegistroDeSessaoPort registroDeSessao;

    public BuscarTreinoRealizadoService(TreinoRealizadoRepositoryPort treinoRepository,
                                        ExercicioRepositoryPort exercicioRepository,
                                        RegistroDeSessaoPort registroDeSessao) {
        this.treinoRepository = treinoRepository;
        this.exercicioRepository = exercicioRepository;
        this.registroDeSessao = registroDeSessao;
    }

    @Override
    public TreinoRealizadoDetalhe executar(UUID usuarioId, UUID sessaoId) {
        TreinoRealizado treino = treinoRepository.buscarPorSessaoId(sessaoId)
                .filter(encontrado -> encontrado.pertenceA(usuarioId))
                .orElseThrow(TreinoNaoEncontradoException::new);
        SessaoDoTreino sessao = registroDeSessao.buscar(usuarioId, sessaoId)
                .orElseThrow(TreinoNaoEncontradoException::new);
        return TreinoDetalhes.montar(treino, sessao,
                ExerciciosDaFicha.carregar(exercicioRepository, treino.exercicioIds()));
    }
}
