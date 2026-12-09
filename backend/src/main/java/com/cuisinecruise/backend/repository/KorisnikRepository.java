
package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.Korisnik;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KorisnikRepository
        extends JpaRepository<Korisnik, String> {

    Optional<Korisnik> findByKorisnickoIme(String korisnickoIme);

    Optional<Korisnik> findByEmailIgnoreCase(String email);

}
