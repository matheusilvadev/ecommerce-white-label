package com.ecommerce.auth.infrastructure.security;

import com.ecommerce.auth.application.port.JwtPort;
import com.ecommerce.auth.domain.AuthUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Component
public class JwtServiceAdapter implements JwtPort {

    private final PrivateKey privateKey;
    private final PublicKey  publicKey;
    private final long       expirationSeconds;

    public JwtServiceAdapter(JwtProperties props) {
        this.privateKey        = parsePrivateKey(props.getPrivateKey());
        this.publicKey         = parsePublicKey(props.getPublicKey());
        this.expirationSeconds = props.getAccessTokenExpiration();
    }

    @Override
    public String generateAccessToken(AuthUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(user.getId().toString())
            .claim("role", user.getRole().name())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(expirationSeconds)))
            .signWith(privateKey, Jwts.SIG.RS256)
            .compact();
    }

    @Override
    public UUID extractUserId(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(publicKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
        return UUID.fromString(claims.getSubject());
    }

    // ── Parsing de chaves PEM ─────────────────────────────────────────────────

    private PrivateKey parsePrivateKey(String pem) {
        try {
            byte[] decoded = decodePem(pem);
            return KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(decoded));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao carregar chave privada JWT", e);
        }
    }

    private PublicKey parsePublicKey(String pem) {
        try {
            byte[] decoded = decodePem(pem);
            return KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(decoded));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao carregar chave pública JWT", e);
        }
    }

    private byte[] decodePem(String pem) {
        String stripped = pem
            .replaceAll("-----BEGIN.*?-----", "")
            .replaceAll("-----END.*?-----", "")
            .replaceAll("\\s+", "");
        return Base64.getDecoder().decode(stripped);
    }
}
