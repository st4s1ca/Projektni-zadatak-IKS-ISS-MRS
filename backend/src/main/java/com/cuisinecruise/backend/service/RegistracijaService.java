package com.cuisinecruise.backend.service;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.cuisinecruise.backend.dto.RegistracijaDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.model.Profil;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.ProfilRepository;
import com.cuisinecruise.backend.security.JwtTokenUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class RegistracijaService {

    private static final Pattern EMAIL = Pattern.compile(
            "^[a-zA-Z0-9.!#$%&'*+/=?^_~{|}`-]+@"
                    + "[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?"
                    + "(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)+$"
    );

    private final KorisnikRepository korisnikRepository;
    private final ProfilRepository profilRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;
    private final EmailService emailService;

    public RegistracijaService(
            KorisnikRepository korisnikRepository,
            ProfilRepository profilRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenUtil jwtTokenUtil,
            EmailService emailService) {

        this.korisnikRepository = korisnikRepository;
        this.profilRepository = profilRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
        this.emailService = emailService;
    }

    public Map<String, String> proveriDostupnost(String korisnickoIme, String email) {
        Map<String, String> greske = new HashMap<>();

        if (korisnickoIme != null) {
            String ime = korisnickoIme.trim();
            if (ime.isBlank() || ime.length() > 60) {
                greske.put("korisnickoIme", "Enter a username of up to 60 characters.");
            } else if (korisnikRepository.findByKorisnickoIme(ime).isPresent()
                    || (ime.contains("@") && korisnikRepository.findByEmailIgnoreCase(ime).isPresent())) {
                greske.put("korisnickoIme", "This username is already taken.");
            }
        }

        if (email != null) {
            String adresa = email.trim().toLowerCase(Locale.ROOT);
            if (adresa.length() > 254 || !EMAIL.matcher(adresa).matches()
                    || adresa.indexOf('@') > 64 || adresa.startsWith(".")
                    || adresa.contains("..") || adresa.contains(".@")) {
                greske.put("email", "Enter a valid email address.");
            } else if (korisnikRepository.findByEmailIgnoreCase(adresa).isPresent()
                    || korisnikRepository.findByKorisnickoIme(adresa).isPresent()) {
                greske.put("email", "This email address is already in use.");
            }
        }

        return greske;
    }

    @Transactional
    public Map<String, String> registruj(RegistracijaDTO zahtev) {
        String ime = zahtev.korisnickoIme() == null ? "" : zahtev.korisnickoIme().trim();
        String email = zahtev.email() == null ? "" : zahtev.email().trim().toLowerCase(Locale.ROOT);
        String lozinka = zahtev.lozinka();

        Map<String, String> greske = proveriDostupnost(ime, email);

        if (lozinka == null || lozinka.isBlank()
                || lozinka.codePointCount(0, lozinka.length()) < 8) {
            greske.put("lozinka", "Use at least 8 characters.");
        } else if (lozinka.getBytes(StandardCharsets.UTF_8).length > 72) {
            greske.put("lozinka", "Password must not exceed 72 bytes.");
        }

        if (zahtev.potvrdaLozinke() == null || !zahtev.potvrdaLozinke().equals(lozinka)) {
            greske.put("potvrdaLozinke", "Passwords do not match.");
        }

        if (!greske.isEmpty()) {
            return greske;
        }

        String id = UUID.randomUUID().toString();
        Korisnik korisnik = new Korisnik(
                id, ime, email, passwordEncoder.encode(lozinka), false, false
        );

        korisnikRepository.saveAndFlush(korisnik);
        profilRepository.saveAndFlush(new Profil(id, null, null, null));

        String token = jwtTokenUtil.generisiAktivacioniToken(id);
        emailService.posaljiAktivacioniEmail(email, token);
        return greske;
    }

    @Transactional
    public boolean aktiviraj(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        String id;
        try {
            id = jwtTokenUtil.proveriAktivacioniToken(token);
        } catch (JWTVerificationException e) {
            return false;
        }

        Korisnik korisnik = korisnikRepository.findById(id).orElse(null);
        if (korisnik == null || korisnik.isAktivanNalog() || korisnik.isAdmin()) {
            return false;
        }

        korisnik.setAktivanNalog(true);
        return true;
    }
}
