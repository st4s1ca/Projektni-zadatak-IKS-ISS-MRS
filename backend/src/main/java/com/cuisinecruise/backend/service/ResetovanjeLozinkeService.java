package com.cuisinecruise.backend.service;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.cuisinecruise.backend.dto.ResetovanjeLozinkeDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.security.JwtTokenUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class ResetovanjeLozinkeService {

    private static final Logger log = LoggerFactory.getLogger(ResetovanjeLozinkeService.class);
    private static final Map<String, String> NEVAZECI_LINK =
            Map.of("token", "This reset link is invalid, expired or already used.");
    private static final Pattern EMAIL = Pattern.compile(
            "^[a-zA-Z0-9.!#$%&'*+/=?^_~{|}`-]+@"
                    + "[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?"
                    + "(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)+$"
    );

    private final KorisnikRepository korisnikRepository;
    private final EntityManager entityManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final TaskExecutor executor;

    public ResetovanjeLozinkeService(
            KorisnikRepository korisnikRepository,
            EntityManager entityManager,
            JwtTokenUtil jwtTokenUtil,
            EmailService emailService,
            PasswordEncoder passwordEncoder,
            @Qualifier("applicationTaskExecutor") TaskExecutor executor) {
        this.korisnikRepository = korisnikRepository;
        this.entityManager = entityManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.executor = executor;
    }

    public boolean zatraziResetovanje(String email) {
        String adresa = email == null ? "" : email.trim();
        if (adresa.length() > 254 || !EMAIL.matcher(adresa).matches()
                || adresa.indexOf('@') > 64 || adresa.startsWith(".")
                || adresa.contains("..") || adresa.contains(".@")) {
            return false;
        }

        // Odgovor ne zavisi od postojanja naloga ni od trajanja slanja imejla.
        executor.execute(() -> korisnikRepository.findByEmailIgnoreCase(adresa)
                .filter(Korisnik::isAktivanNalog)
                .ifPresent(this::posaljiLink));
        return true;
    }

    private void posaljiLink(Korisnik korisnik) {
        String token = jwtTokenUtil.generisiTokenZaResetovanje(
                korisnik.getId(), korisnik.getLozinka()
        );
        try {
            emailService.posaljiEmailZaResetovanjeLozinke(korisnik.getEmail(), token);
        } catch (MailException e) {
            log.warn("Slanje imejla za resetovanje lozinke nije uspelo.");
        }
    }

    @Transactional
    public Map<String, String> resetujLozinku(ResetovanjeLozinkeDTO zahtev) {
        if (zahtev == null || zahtev.token() == null || zahtev.token().isBlank()) {
            return NEVAZECI_LINK;
        }

        DecodedJWT token;
        try {
            token = jwtTokenUtil.proveriTokenZaResetovanje(zahtev.token());
        } catch (JWTVerificationException e) {
            return NEVAZECI_LINK;
        }

        // Samo jedan zahtev moze da proveri verziju i izmeni lozinku u isto vreme.
        Korisnik korisnik = entityManager.find(
                Korisnik.class, token.getSubject(), LockModeType.PESSIMISTIC_WRITE
        );
        if (korisnik == null || !korisnik.isAktivanNalog()
                || !jwtTokenUtil.verzijaLozinke(korisnik.getLozinka())
                        .equals(token.getClaim("verzija").asString())) {
            return NEVAZECI_LINK;
        }

        String nova = zahtev.novaLozinka();
        if (nova == null || nova.isBlank() || nova.codePointCount(0, nova.length()) < 8) {
            return Map.of("novaLozinka", "Use at least 8 characters.");
        }
        if (nova.getBytes(StandardCharsets.UTF_8).length > 72) {
            return Map.of("novaLozinka", "Password must not exceed 72 bytes.");
        }
        if (!nova.equals(zahtev.potvrdaNoveLozinke())) {
            return Map.of("potvrdaNoveLozinke", "Passwords do not match.");
        }
        if (passwordEncoder.matches(nova, korisnik.getLozinka())) {
            return Map.of("novaLozinka", "Choose a password different from your current one.");
        }

        korisnik.setLozinka(passwordEncoder.encode(nova));
        return Map.of();
    }
}
