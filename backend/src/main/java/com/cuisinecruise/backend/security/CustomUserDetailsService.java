
package com.cuisinecruise.backend.security;

import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private KorisnikRepository korisnikRepository;

    @Override
    public UserDetails loadUserByUsername(String identifikator)
            throws UsernameNotFoundException {

        if (identifikator == null || identifikator.isBlank()) {
            throw new UsernameNotFoundException(
                    "Korisnik nije pronadjen."
            );
        }

        String unos = identifikator.trim();

        Korisnik korisnik = korisnikRepository
                .findByKorisnickoIme(unos)
                .or(() -> korisnikRepository.findByEmailIgnoreCase(unos))
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Korisnik nije pronadjen."
                        )
                );

        String uloga = korisnik.isAdmin()
                ? "ADMIN"
                : "USER";

        return User.withUsername(korisnik.getKorisnickoIme())
                .password(korisnik.getLozinka())
                .roles(uloga)
                .disabled(!korisnik.isAktivanNalog())
                .build();
    }
}
