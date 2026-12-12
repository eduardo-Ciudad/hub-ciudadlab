package br.com.ciudadlab.hub.modules.auth.adapter.out.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderAdapterTest {

    private static final Duration VALIDADE = Duration.ofMinutes(15);
    private static final SecretKey CHAVE = new SecretKeySpec(
            "chave-de-teste-com-pelo-menos-32-bytes!!".getBytes(StandardCharsets.UTF_8), "HmacSHA256");

    private final JwtDecoder decoder = NimbusJwtDecoder.withSecretKey(CHAVE).macAlgorithm(MacAlgorithm.HS256).build();

    private JwtTokenProviderAdapter adapterComRelogioEm(Instant instante) {
        Clock clock = Clock.fixed(instante, ZoneOffset.UTC);
        return new JwtTokenProviderAdapter(new NimbusJwtEncoder(new ImmutableSecret<>(CHAVE)), clock, VALIDADE);
    }

    @Test
    void deveGerarAccessTokenValidoComIdDoUsuarioNoSubject() {
        Instant agora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        UUID usuarioId = UUID.randomUUID();

        String token = adapterComRelogioEm(agora).gerarAccessToken(usuarioId);
        Jwt jwt = decoder.decode(token);

        assertThat(jwt.getSubject()).isEqualTo(usuarioId.toString());
        assertThat(jwt.getClaimAsString("iss")).isEqualTo(JwtTokenProviderAdapter.ISSUER);
        assertThat(jwt.getIssuedAt()).isEqualTo(agora);
        assertThat(jwt.getExpiresAt()).isEqualTo(agora.plus(VALIDADE));
        assertThat(jwt.getHeaders()).containsEntry("alg", "HS256");
    }

    @Test
    void deveRejeitarTokenExpirado() {
        Instant umaHoraAtras = Instant.now().minus(Duration.ofHours(1));

        String token = adapterComRelogioEm(umaHoraAtras).gerarAccessToken(UUID.randomUUID());

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void deveRejeitarTokenComAssinaturaAlterada() {
        String token = adapterComRelogioEm(Instant.now()).gerarAccessToken(UUID.randomUUID());
        String assinatura = token.substring(token.lastIndexOf('.') + 1);
        char trocado = assinatura.charAt(0) == 'A' ? 'B' : 'A';
        String adulterado = token.substring(0, token.lastIndexOf('.') + 1) + trocado + assinatura.substring(1);

        assertThatThrownBy(() -> decoder.decode(adulterado)).isInstanceOf(JwtException.class);
    }

    @Test
    void deveRejeitarTokenAssinadoComOutraChave() {
        SecretKey outraChave = new SecretKeySpec(
                "outra-chave-de-teste-com-32-bytes-ou-mais".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtTokenProviderAdapter outro = new JwtTokenProviderAdapter(
                new NimbusJwtEncoder(new ImmutableSecret<>(outraChave)), Clock.systemUTC(), VALIDADE);

        String token = outro.gerarAccessToken(UUID.randomUUID());

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void deveGerarRefreshTokensAleatoriosEmBase64Url() {
        JwtTokenProviderAdapter adapter = adapterComRelogioEm(Instant.now());
        Set<String> gerados = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            gerados.add(adapter.gerarRefreshToken());
        }

        assertThat(gerados).hasSize(100);
        assertThat(gerados).allSatisfy(token -> assertThat(token).hasSize(43).matches("^[A-Za-z0-9_-]+$"));
    }

    @Test
    void deveCalcularHashSha256EmHexadecimalComSessentaEQuatroCaracteres() throws Exception {
        JwtTokenProviderAdapter adapter = adapterComRelogioEm(Instant.now());
        String esperado = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest("meu-refresh".getBytes(StandardCharsets.UTF_8)));

        String hash = adapter.calcularHash("meu-refresh");

        assertThat(hash).isEqualTo(esperado).hasSize(64).matches("^[0-9a-f]+$");
        assertThat(adapter.calcularHash("meu-refresh")).isEqualTo(hash);
        assertThat(adapter.calcularHash("outro-refresh")).isNotEqualTo(hash);
    }
}
