
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.LoginRequestDTO;
import com.cuisinecruise.backend.dto.LoginResponseDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.security.JwtTokenUtil;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final KorisnikRepository korisnikRepository;
    private final JwtTokenUtil jwtTokenUtil;

    public AuthController(
            AuthenticationConfiguration authenticationConfiguration,
            KorisnikRepository korisnikRepository,
            JwtTokenUtil jwtTokenUtil) {

        this.authenticationManager =
                authenticationConfiguration.getAuthenticationManager();

        this.korisnikRepository = korisnikRepository;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO zahtev) {

        if (zahtev.getKorisnickoIme() == null
                || zahtev.getKorisnickoIme().isBlank()
                || zahtev.getLozinka() == null
                || zahtev.getLozinka().isBlank()) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        try {

            Authentication autentifikacija =
                    authenticationManager.authenticate(
                            UsernamePasswordAuthenticationToken
                                    .unauthenticated(
                                            zahtev.getKorisnickoIme().trim(),
                                            zahtev.getLozinka()
                                    )
                    );

            // Stvarno korisnicko ime, cak i kod prijave emailom
            String korisnickoIme = autentifikacija.getName();

            Korisnik korisnik = korisnikRepository
                    .findByKorisnickoIme(korisnickoIme)
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Autentifikovani korisnik nije u bazi."
                            )
                    );

            String token =
                    jwtTokenUtil.generisiToken(korisnickoIme);

            String uloga = korisnik.isAdmin()
                    ? "ADMIN"
                    : "USER";

            LoginResponseDTO odgovor = new LoginResponseDTO(
                    token,
                    korisnik.getId(),
                    korisnik.getKorisnickoIme(),
                    uloga
            );

            return ResponseEntity.ok(odgovor);

        } catch (AuthenticationException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }
    }
}
