
package com.cuisinecruise.backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class JwtTokenUtil {

    private static final String ISSUER = "CuisineCruise";
    private static final String ACTIVATION_ISSUER = "CuisineCruise-activation";

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final JWTVerifier activationVerifier;

    public JwtTokenUtil(@Value("${JWT_SECRET}") String secret) {

        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET mora imati najmanje 32 bajta."
            );
        }

        this.algorithm = Algorithm.HMAC256(secret);

        this.verifier = JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build();

        this.activationVerifier = JWT.require(algorithm)
                .withIssuer(ACTIVATION_ISSUER)
                .build();
    }

    // Generisanje JWT tokena
    public String generisiToken(String korisnickoIme) {

        Instant sada = Instant.now();

        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(korisnickoIme)
                .withIssuedAt(sada)
                .withExpiresAt(sada.plus(1, ChronoUnit.HOURS))
                .sign(algorithm);
    }

    // Provera tokena i citanje korisnickog imena
    public String proveriToken(String token) {

        DecodedJWT jwt = verifier.verify(token);

        return jwt.getSubject();
    }

    public String generisiAktivacioniToken(String korisnikId) {
        Instant sada = Instant.now();

        return JWT.create()
                .withIssuer(ACTIVATION_ISSUER)
                .withSubject(korisnikId)
                .withIssuedAt(sada)
                .withExpiresAt(sada.plus(1, ChronoUnit.DAYS))
                .sign(algorithm);
    }

    public String proveriAktivacioniToken(String token) {
        return activationVerifier.verify(token).getSubject();
    }
}
