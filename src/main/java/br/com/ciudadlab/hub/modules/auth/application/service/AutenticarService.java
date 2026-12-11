package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.exception.CredenciaisInvalidasException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.AutenticarComando;
import br.com.ciudadlab.hub.modules.auth.application.port.in.AutenticarUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.TokensEmitidos;
import br.com.ciudadlab.hub.modules.auth.application.port.out.SenhaEncoderPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.UsuarioRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.domain.exception.EmailInvalidoException;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class AutenticarService implements AutenticarUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final SenhaEncoderPort senhaEncoder;
    private final EmissorDeTokens emissorDeTokens;

    public AutenticarService(UsuarioRepositoryPort usuarioRepository,
                             SenhaEncoderPort senhaEncoder,
                             EmissorDeTokens emissorDeTokens) {
        this.usuarioRepository = usuarioRepository;
        this.senhaEncoder = senhaEncoder;
        this.emissorDeTokens = emissorDeTokens;
    }

    @Override
    public TokensEmitidos executar(AutenticarComando comando) {
        if (comando.senha() == null) {
            throw new CredenciaisInvalidasException();
        }

        Email email = converterEmail(comando.email());

        Usuario usuario = usuarioRepository.buscarPorEmail(email)
                .filter(encontrado -> senhaEncoder.confere(comando.senha(), encontrado.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);

        return emissorDeTokens.emitirPara(usuario.getId());
    }

    private Email converterEmail(String valor) {
        try {
            return new Email(valor);
        } catch (EmailInvalidoException e) {
            throw new CredenciaisInvalidasException();
        }
    }
}
