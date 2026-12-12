package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoRegistrada;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.CompromissoVinculado;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.CompromissoVinculoPort;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoIdEmUsoException;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoInvalidaException;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.shared.time.Fuso;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

@Transactional
public class RegistrarSessaoService implements RegistrarSessaoUseCase {

    private final SessaoRepositoryPort sessaoRepository;
    private final CompromissoVinculoPort compromissoVinculo;
    private final Clock clock;

    public RegistrarSessaoService(SessaoRepositoryPort sessaoRepository,
                                  CompromissoVinculoPort compromissoVinculo,
                                  Clock clock) {
        this.sessaoRepository = sessaoRepository;
        this.compromissoVinculo = compromissoVinculo;
        this.clock = clock;
    }

    @Override
    public SessaoRegistrada executar(RegistrarSessaoComando comando) {
        if (comando.id() == null) {
            throw new SessaoInvalidaException("O id da sessão é obrigatório");
        }

        Optional<Sessao> existente = sessaoRepository.buscarPorId(comando.id());
        if (existente.isPresent()) {
            if (!existente.get().pertenceA(comando.usuarioId())) {
                throw new SessaoIdEmUsoException();
            }
            return new SessaoRegistrada(SessaoDetalhe.de(existente.get()), false);
        }

        Sessao sessao = Sessao.registrar(comando.id(), comando.usuarioId(), comando.compromissoId(), comando.tipo(),
                comando.titulo(), comando.inicio(), comando.fim(), comando.duracaoSegundos(), comando.distanciaKm(),
                comando.observacao(), clock.instant());

        CompromissoVinculado vinculado = comando.compromissoId() == null ? null : validarVinculo(comando, sessao);

        Sessao salva = sessaoRepository.salvar(sessao);

        if (vinculado != null) {
            LocalDate dia = LocalDate.ofInstant(sessao.getInicio(), Fuso.SAO_PAULO);
            if (vinculado.dias().contains(dia.getDayOfWeek())) {
                compromissoVinculo.concluir(comando.usuarioId(), vinculado.id(), dia);
            }
        }

        return new SessaoRegistrada(SessaoDetalhe.de(salva), true);
    }

    private CompromissoVinculado validarVinculo(RegistrarSessaoComando comando, Sessao sessao) {
        CompromissoVinculado vinculado = compromissoVinculo.buscarDoUsuario(comando.usuarioId(), comando.compromissoId())
                .orElseThrow(() -> new SessaoInvalidaException("Compromisso vinculado não encontrado"));

        if (vinculado.modulo() != sessao.getModulo()) {
            throw new SessaoInvalidaException("O compromisso vinculado não é do mesmo módulo da sessão");
        }
        return vinculado;
    }
}
