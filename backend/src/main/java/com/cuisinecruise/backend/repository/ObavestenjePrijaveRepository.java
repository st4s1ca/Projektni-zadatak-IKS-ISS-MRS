package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.ObavestenjePrijave;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ObavestenjePrijaveRepository extends JpaRepository<ObavestenjePrijave, Long> {
    List<ObavestenjePrijave> findByKorisnikIdOrderByDatumKreiranjaDescIdDesc(String korisnikId);
}
