package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.KorisnickaNamirnica;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface KorisnickaNamirnicaRepository extends JpaRepository<KorisnickaNamirnica, Long> {
    @EntityGraph(attributePaths = "namirnica")
    List<KorisnickaNamirnica> findByKorisnikIdOrderByIdDesc(String korisnikId);

    @EntityGraph(attributePaths = "namirnica")
    Optional<KorisnickaNamirnica> findByIdAndKorisnikId(Long id, String korisnikId);

    @EntityGraph(attributePaths = "namirnica")
    List<KorisnickaNamirnica> findByDatumIstekaBetweenAndObavestenoZaRokIsNull(
            LocalDate od, LocalDate doDatuma);
}
