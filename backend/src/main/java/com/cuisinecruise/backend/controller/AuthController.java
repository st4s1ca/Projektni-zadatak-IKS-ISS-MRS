
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.LoginRequestDTO;
import com.cuisinecruise.backend.dto.LoginResponseDTO;
import com.cuisinecruise.backend.dto.RegistracijaDTO;
import com.cuisinecruise.backend.dto.ResetovanjeLozinkeDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.security.JwtTokenUtil;
import com.cuisinecruise.backend.service.RegistracijaService;
import com.cuisinecruise.backend.service.ResetovanjeLozinkeService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final KorisnikRepository korisnikRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final RegistracijaService registracijaService;
    private final ResetovanjeLozinkeService resetovanjeLozinkeService;

    public AuthController(
            AuthenticationConfiguration authenticationConfiguration,
            KorisnikRepository korisnikRepository,
            JwtTokenUtil jwtTokenUtil,
            RegistracijaService registracijaService,
            ResetovanjeLozinkeService resetovanjeLozinkeService) {

        this.authenticationManager =
                authenticationConfiguration.getAuthenticationManager();

        this.korisnikRepository = korisnikRepository;
        this.jwtTokenUtil = jwtTokenUtil;
        this.registracijaService = registracijaService;
        this.resetovanjeLozinkeService = resetovanjeLozinkeService;
    }

    @PostMapping("/availability")
    public Map<String, String> proveriDostupnost(@RequestBody Map<String, String> zahtev) {
        return registracijaService.proveriDostupnost(
                zahtev.get("korisnickoIme"), zahtev.get("email")
        );
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registruj(@RequestBody RegistracijaDTO zahtev) {
        try {
            Map<String, String> greske = registracijaService.registruj(zahtev);
            if (!greske.isEmpty()) {
                return ResponseEntity.badRequest().body(greske);
            }

            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (DataIntegrityViolationException e) {
            // Drugi zahtev je mogao da zauzme ime ili email posle provere.
            Map<String, String> greske = registracijaService.proveriDostupnost(
                    zahtev.korisnickoIme(), zahtev.email()
            );
            if (greske.isEmpty()) {
                throw e;
            }
            return ResponseEntity.status(HttpStatus.CONFLICT).body(greske);
        } catch (MailException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }

    @PostMapping("/activate")
    public ResponseEntity<Void> aktiviraj(@RequestBody Map<String, String> zahtev) {
        if (!registracijaService.aktiviraj(zahtev.get("token"))) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> zaboravljenaLozinka(@RequestBody Map<String, String> zahtev) {
        if (!resetovanjeLozinkeService.zatraziResetovanje(zahtev.get("email"))) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetujLozinku(@RequestBody ResetovanjeLozinkeDTO zahtev) {
        Map<String, String> greske = resetovanjeLozinkeService.resetujLozinku(zahtev);
        if (!greske.isEmpty()) {
            return ResponseEntity.badRequest().body(greske);
        }
        return ResponseEntity.noContent().build();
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
