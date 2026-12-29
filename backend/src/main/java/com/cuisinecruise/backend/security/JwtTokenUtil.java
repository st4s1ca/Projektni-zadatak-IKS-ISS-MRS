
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
import java.util.Base64;

@Component
public class JwtTokenUtil {

    private static final String ISSUER = "CuisineCruise";
    private static final String ACTIVATION_ISSUER = "CuisineCruise-activation";
    private static final String RESET_ISSUER = "CuisineCruise-password-reset";

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final JWTVerifier activationVerifier;
    private final JWTVerifier resetVerifier;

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

        this.resetVerifier = JWT.require(algorithm)
                .withIssuer(RESET_ISSUER)
                .withClaimPresence("exp")
                .withClaimPresence("sub")
                .withClaimPresence("verzija")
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

    public String generisiTokenZaResetovanje(String korisnikId, String hesLozinke) {
        Instant sada = Instant.now();
        return JWT.create()
                .withIssuer(RESET_ISSUER)
                .withSubject(korisnikId)
                .withClaim("verzija", verzijaLozinke(hesLozinke))
                .withIssuedAt(sada)
                .withExpiresAt(sada.plus(30, ChronoUnit.MINUTES))
                .sign(algorithm);
    }

    public DecodedJWT proveriTokenZaResetovanje(String token) {
        return resetVerifier.verify(token);
    }

    // Potpis se menja sa lozinkom, a BCrypt hes se ne salje u linku.
    public String verzijaLozinke(String hesLozinke) {
        byte[] potpis = algorithm.sign(
                RESET_ISSUER.getBytes(StandardCharsets.UTF_8),
                hesLozinke.getBytes(StandardCharsets.UTF_8)
        );
        return Base64.getUrlEncoder().withoutPadding().encodeToString(potpis);
    }
}
