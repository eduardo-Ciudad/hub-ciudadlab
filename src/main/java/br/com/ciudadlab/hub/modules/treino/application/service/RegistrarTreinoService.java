package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.RegistrarTreinoComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.RegistrarTreinoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRealizadoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRegistrado;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.RegistroDeSessaoPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.SessaoDoTreino;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.SessaoJaRegistradaSemTreinoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaDoTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Transactional
public class RegistrarTreinoService implements RegistrarTreinoUseCase {

    static final String TITULO_TREINO_LIVRE = "Treino livre";

    private final TreinoRealizadoRepositoryPort treinoRepository;
    private final FichaTreinoRepositoryPort fichaRepository;
    private final ExercicioRepositoryPort exercicioRepository;
    private final RegistroDeSessaoPort registroDeSessao;
    private final Clock clock;

    public RegistrarTreinoService(TreinoRealizadoRepositoryPort treinoRepository,
                                  FichaTreinoRepositoryPort fichaRepository,
                                  ExercicioRepositoryPort exercicioRepository,
                                  RegistroDeSessaoPort registroDeSessao,
                                  Clock clock) {
        this.treinoRepository = treinoRepository;
        this.fichaRepository = fichaRepository;
        this.exercicioRepository = exercicioRepository;
        this.registroDeSessao = registroDeSessao;
        this.clock = clock;
    }

    @Override
    public TreinoRegistrado executar(RegistrarTreinoComando comando) {
        if (comando.sessaoId() == null) {
            throw new TreinoInvalidoException("O id da sessão é obrigatório");
        }

        Optional<TreinoRealizado> existente = treinoRepository.buscarPorSessaoId(comando.sessaoId())
                .filter(treino -> treino.pertenceA(comando.usuarioId()));
        if (existente.isPresent()) {
            return new TreinoRegistrado(detalhar(existente.get(), comando.usuarioId()), false);
        }

        FichaDoTreino ficha = comando.fichaId() == null ? null : buscarFicha(comando);
        TreinoRealizado treino = TreinoRealizado.registrar(comando.sessaoId(), comando.usuarioId(), ficha,
                comando.exercicios(), clock.instant());

        Map<UUID, Exercicio> exercicios = ExerciciosDaFicha.carregar(exercicioRepository, treino.exercicioIds());
        ExerciciosDaFicha.exigirDisponiveis(comando.usuarioId(), treino.exercicioIds(), exercicios);

        SessaoDoTreino sessao = registroDeSessao.registrarAcademia(comando.sessaoId(), comando.usuarioId(),
                comando.compromissoId(), ficha == null ? TITULO_TREINO_LIVRE : ficha.tituloDaSessao(),
                comando.inicio(), comando.fim(), comando.duracaoSegundos(), comando.observacao());
        if (!sessao.criada()) {
            throw new SessaoJaRegistradaSemTreinoException();
        }

        TreinoRealizado salvo = treinoRepository.salvar(treino);
        return new TreinoRegistrado(TreinoDetalhes.montar(salvo, sessao, exercicios), true);
    }

    private FichaDoTreino buscarFicha(RegistrarTreinoComando comando) {
        return fichaRepository.buscarPorId(comando.fichaId())
                .filter(ficha -> ficha.pertenceA(comando.usuarioId()))
                .map(FichaDoTreino::de)
                .orElseThrow(FichaTreinoNaoEncontradaException::new);
    }

    private TreinoRealizadoDetalhe detalhar(TreinoRealizado treino, UUID usuarioId) {
        SessaoDoTreino sessao = registroDeSessao.buscar(usuarioId, treino.getSessaoId())
                .orElseThrow(TreinoNaoEncontradoException::new);
        return TreinoDetalhes.montar(treino, sessao,
                ExerciciosDaFicha.carregar(exercicioRepository, treino.exercicioIds()));
    }
}
