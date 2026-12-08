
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
    public UserDetails loadUserByUsername(String korisnickoIme)
            throws UsernameNotFoundException {

        Korisnik korisnik = korisnikRepository
                .findByKorisnickoIme(korisnickoIme)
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
