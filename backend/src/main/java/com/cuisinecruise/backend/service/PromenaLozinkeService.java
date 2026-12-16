
package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.PromenaLozinkeDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class PromenaLozinkeService {

    private final KorisnikRepository korisnikRepository;
    private final PasswordEncoder passwordEncoder;

    public PromenaLozinkeService(
            KorisnikRepository korisnikRepository,
            PasswordEncoder passwordEncoder) {

        this.korisnikRepository = korisnikRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void promeniLozinku(
            String korisnickoIme,
            PromenaLozinkeDTO zahtev) {

        if (zahtev == null) {
            throw new IllegalArgumentException(
                    "Podaci za promenu lozinke su obavezni."
            );
        }

        if (korisnickoIme == null ||
                korisnickoIme.isBlank()) {

            throw new UsernameNotFoundException(
                    "Prijavljeni korisnik nije pronadjen."
            );
        }

        Korisnik korisnik = korisnikRepository
                .findByKorisnickoIme(korisnickoIme)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Prijavljeni korisnik nije pronadjen."
                        )
                );

        String trenutna = zahtev.trenutnaLozinka();
        String nova = zahtev.novaLozinka();
        String potvrda = zahtev.potvrdaNoveLozinke();

        // Provera trenutne lozinke
        if (trenutna == null || trenutna.isEmpty()) {
            throw new IllegalArgumentException(
                    "Trenutna lozinka je obavezna."
            );
        }

        if (!passwordEncoder.matches(
                trenutna,
                korisnik.getLozinka())) {

            throw new IllegalArgumentException(
                    "Trenutna lozinka nije ispravna."
            );
        }

        // Validacija nove lozinke
        if (nova == null || nova.isBlank()) {
            throw new IllegalArgumentException(
                    "Nova lozinka je obavezna."
            );
        }

        int brojKaraktera = nova.codePointCount(
                0, nova.length()
        );

        if (brojKaraktera < 8) {
            throw new IllegalArgumentException(
                    "Nova lozinka mora imati najmanje 8 karaktera."
            );
        }

        // BCrypt koristi najvise 72 bajta ulaza
        if (nova.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Nova lozinka ne sme biti duza od 72 bajta."
            );
        }

        if (potvrda == null || potvrda.isEmpty()) {
            throw new IllegalArgumentException(
                    "Potvrda nove lozinke je obavezna."
            );
        }

        if (!nova.equals(potvrda)) {
            throw new IllegalArgumentException(
                    "Nova lozinka i potvrda se ne poklapaju."
            );
        }

        // Nova lozinka ne sme biti ista kao stara
        if (passwordEncoder.matches(
                nova,
                korisnik.getLozinka())) {

            throw new IllegalArgumentException(
                    "Nova lozinka mora biti drugacija od trenutne."
            );
        }

        // Cuvamo iskljucivo BCrypt hes
        korisnik.setLozinka(
                passwordEncoder.encode(nova)
        );

        korisnikRepository.save(korisnik);
    }
}
