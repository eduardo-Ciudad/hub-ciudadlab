package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.exception.EmailJaCadastradoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.RegistroDesabilitadoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.SenhaFracaException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RegistrarUsuarioComando;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RegistrarUsuarioUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.UsuarioRegistrado;
import br.com.ciudadlab.hub.modules.auth.application.port.out.SenhaEncoderPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.UsuarioRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class RegistrarUsuarioService implements RegistrarUsuarioUseCase {

    static final int TAMANHO_MINIMO_SENHA = 8;

    private final UsuarioRepositoryPort usuarioRepository;
    private final SenhaEncoderPort senhaEncoder;
    private final Clock clock;
    private final boolean registroHabilitado;

    public RegistrarUsuarioService(UsuarioRepositoryPort usuarioRepository,
                                   SenhaEncoderPort senhaEncoder,
                                   Clock clock,
                                   boolean registroHabilitado) {
        this.usuarioRepository = usuarioRepository;
        this.senhaEncoder = senhaEncoder;
        this.clock = clock;
        this.registroHabilitado = registroHabilitado;
    }

    @Override
    public UsuarioRegistrado executar(RegistrarUsuarioComando comando) {
        if (!registroHabilitado) {
            throw new RegistroDesabilitadoException();
        }

        Email email = new Email(comando.email());

        if (usuarioRepository.existePorEmail(email)) {
            throw new EmailJaCadastradoException();
        }

        validarSenha(comando.senha());

        String senhaHash = senhaEncoder.codificar(comando.senha());
        Usuario usuario = Usuario.novo(comando.nome(), email, senhaHash, clock.instant());
        Usuario salvo = usuarioRepository.salvar(usuario);

        return new UsuarioRegistrado(salvo.getId(), salvo.getNome(), salvo.getEmail().valor());
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new SenhaFracaException(TAMANHO_MINIMO_SENHA);
        }
    }
}
