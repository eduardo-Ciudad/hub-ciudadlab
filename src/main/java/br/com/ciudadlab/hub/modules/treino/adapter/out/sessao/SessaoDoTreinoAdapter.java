package br.com.ciudadlab.hub.modules.treino.adapter.out.sessao;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoRegistrada;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import br.com.ciudadlab.hub.modules.treino.application.port.out.RegistroDeSessaoPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.SessaoDoTreino;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
public class SessaoDoTreinoAdapter implements RegistroDeSessaoPort {

    private final RegistrarSessaoUseCase registrarSessao;
    private final SessaoRepositoryPort sessaoRepository;

    public SessaoDoTreinoAdapter(RegistrarSessaoUseCase registrarSessao, SessaoRepositoryPort sessaoRepository) {
        this.registrarSessao = registrarSessao;
        this.sessaoRepository = sessaoRepository;
    }

    @Override
    public SessaoDoTreino registrarAcademia(UUID sessaoId, UUID usuarioId, UUID compromissoId, String titulo,
                                            Instant inicio, Instant fim, Integer duracaoSegundos,
                                            String observacao) {
        SessaoRegistrada registrada = registrarSessao.executar(new RegistrarSessaoComando(sessaoId, usuarioId,
                compromissoId, TipoSessao.ACADEMIA, titulo, inicio, fim, duracaoSegundos, null, observacao));
        return converter(registrada.sessao(), registrada.criada());
    }

    @Override
    public Optional<SessaoDoTreino> buscar(UUID usuarioId, UUID sessaoId) {
        return sessaoRepository.buscarPorId(sessaoId)
                .filter(sessao -> sessao.pertenceA(usuarioId))
                .map(sessao -> converter(SessaoDetalhe.de(sessao), false));
    }

    private SessaoDoTreino converter(SessaoDetalhe sessao, boolean criada) {
        return new SessaoDoTreino(sessao.id(), sessao.titulo(), sessao.inicio(), sessao.fim(),
                sessao.duracaoSegundos(), sessao.observacao(), criada);
    }
}
