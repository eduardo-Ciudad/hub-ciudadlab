package br.com.ciudadlab.hub.modules.auth.config;

import br.com.ciudadlab.hub.modules.auth.adapter.out.security.BCryptSenhaEncoderAdapter;
import br.com.ciudadlab.hub.modules.auth.adapter.out.security.JwtTokenProviderAdapter;
import br.com.ciudadlab.hub.modules.auth.application.port.in.AutenticarUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.BuscarPerfilUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.LogoutUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RegistrarUsuarioUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RenovarTokenUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.SenhaEncoderPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.TokenProviderPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.UsuarioRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.application.service.AutenticarService;
import br.com.ciudadlab.hub.modules.auth.application.service.BuscarPerfilService;
import br.com.ciudadlab.hub.modules.auth.application.service.EmissorDeTokens;
import br.com.ciudadlab.hub.modules.auth.application.service.LogoutService;
import br.com.ciudadlab.hub.modules.auth.application.service.RegistrarUsuarioService;
import br.com.ciudadlab.hub.modules.auth.application.service.RenovarTokenService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Clock;
import java.util.Base64;

@Configuration
@EnableConfigurationProperties(AuthProperties.class)
public class AuthBeanConfig {

    static final int TAMANHO_MINIMO_CHAVE_BYTES = 32;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKey jwtSecretKey(AuthProperties properties) {
        return criarChave(properties.jwt().secret());
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(JwtTokenProviderAdapter.ISSUER));
        return decoder;
    }

    @Bean
    TokenProviderPort tokenProvider(JwtEncoder jwtEncoder, Clock clock, AuthProperties properties) {
        return new JwtTokenProviderAdapter(jwtEncoder, clock, properties.jwt().accessTokenExpiracao());
    }

    @Bean
    SenhaEncoderPort senhaEncoder(PasswordEncoder passwordEncoder) {
        return new BCryptSenhaEncoderAdapter(passwordEncoder);
    }

    @Bean
    EmissorDeTokens emissorDeTokens(TokenProviderPort tokenProvider,
                                    RefreshTokenRepositoryPort refreshTokenRepository,
                                    Clock clock,
                                    AuthProperties properties) {
        return new EmissorDeTokens(tokenProvider, refreshTokenRepository, clock, properties.jwt().refreshTokenExpiracao());
    }

    @Bean
    RegistrarUsuarioUseCase registrarUsuarioUseCase(UsuarioRepositoryPort usuarioRepository,
                                                    SenhaEncoderPort senhaEncoder,
                                                    Clock clock,
                                                    AuthProperties properties) {
        return new RegistrarUsuarioService(usuarioRepository, senhaEncoder, clock, properties.registro().habilitado());
    }

    @Bean
    AutenticarUseCase autenticarUseCase(UsuarioRepositoryPort usuarioRepository,
                                        SenhaEncoderPort senhaEncoder,
                                        EmissorDeTokens emissorDeTokens) {
        return new AutenticarService(usuarioRepository, senhaEncoder, emissorDeTokens);
    }

    @Bean
    RenovarTokenUseCase renovarTokenUseCase(TokenProviderPort tokenProvider,
                                            RefreshTokenRepositoryPort refreshTokenRepository,
                                            EmissorDeTokens emissorDeTokens,
                                            Clock clock) {
        return new RenovarTokenService(tokenProvider, refreshTokenRepository, emissorDeTokens, clock);
    }

    @Bean
    LogoutUseCase logoutUseCase(TokenProviderPort tokenProvider, RefreshTokenRepositoryPort refreshTokenRepository) {
        return new LogoutService(tokenProvider, refreshTokenRepository);
    }

    @Bean
    BuscarPerfilUseCase buscarPerfilUseCase(UsuarioRepositoryPort usuarioRepository) {
        return new BuscarPerfilService(usuarioRepository);
    }

    static SecretKey criarChave(String secretBase64) {
        if (secretBase64 == null || secretBase64.isBlank()) {
            throw new IllegalStateException("JWT_SECRET não configurado");
        }

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(secretBase64.strip());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("JWT_SECRET deve estar em Base64", e);
        }

        if (bytes.length < TAMANHO_MINIMO_CHAVE_BYTES) {
            throw new IllegalStateException("JWT_SECRET deve ter pelo menos " + TAMANHO_MINIMO_CHAVE_BYTES + " bytes");
        }

        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
