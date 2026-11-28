package com.example.reparatec2.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.reparatec2.models.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final long expirationSeconds;

    public JwtService(
            @Value("${jwt.secreto}") String secret,
            @Value("${jwt.expiracion-horas}") long expirationSeconds) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("app.jwt.secret no puede estar vacio");
        }
        this.algorithm = Algorithm.HMAC256(secret);
        this.expirationSeconds = expirationSeconds;
        this.verifier = JWT.require(this.algorithm)
                .build();
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plusSeconds(expirationSeconds);

        return JWT.create()
                .withSubject(String.valueOf(usuario.getId()))
                .withClaim("correo", usuario.getCorreo())
                .withClaim("rol", usuario.getRol())
                .withIssuedAt(Date.from(ahora))
                .withExpiresAt(Date.from(expira))
                .sign(algorithm);
    }

    public DecodedJWT verificarToken(String token) {
        return verifier.verify(token);
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
