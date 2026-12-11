package br.com.ciudadlab.hub.modules.auth.adapter.out.security;

import br.com.ciudadlab.hub.modules.auth.application.port.out.TokenProviderPort;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

public class JwtTokenProviderAdapter implements TokenProviderPort {

    public static final String ISSUER = "hub-api";
    private static final int TAMANHO_REFRESH_TOKEN_BYTES = 32;

    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final Duration validadeAccessToken;
    private final SecureRandom secureRandom = new SecureRandom();

    public JwtTokenProviderAdapter(JwtEncoder jwtEncoder, Clock clock, Duration validadeAccessToken) {
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.validadeAccessToken = validadeAccessToken;
    }

    @Override
    public String gerarAccessToken(UUID usuarioId) {
        Instant agora = clock.instant();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(usuarioId.toString())
                .issuedAt(agora)
                .expiresAt(agora.plus(validadeAccessToken))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Override
    public String gerarRefreshToken() {
        byte[] bytes = new byte[TAMANHO_REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override
    public String calcularHash(String refreshToken) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(refreshToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível na JVM", e);
        }
    }
}
