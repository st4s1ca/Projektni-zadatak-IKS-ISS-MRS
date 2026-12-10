package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.dto.OcenaStatistikaDTO;
import com.cuisinecruise.backend.model.OcenaRecepta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OcenaReceptaRepository extends JpaRepository<OcenaRecepta, Long> {

    Optional<OcenaRecepta> findByReceptIdAndKorisnikId(Long receptId, String korisnikId);

    @Query("""
            SELECT new com.cuisinecruise.backend.dto.OcenaStatistikaDTO(
                o.receptId, AVG(o.ocena), COUNT(o)
            )
            FROM OcenaRecepta o
            WHERE o.receptId IN :receptIds
            GROUP BY o.receptId
            """)
    List<OcenaStatistikaDTO> findStatistike(@Param("receptIds") Collection<Long> receptIds);


    @Modifying
    @Query(value = """
            INSERT INTO ocena_recepta (recept_id, korisnik_id, ocena, datum_ocenjivanja)
            VALUES (:receptId, :korisnikId, :ocena, CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
            ON CONFLICT (recept_id, korisnik_id)
            DO UPDATE SET ocena = EXCLUDED.ocena,
                          datum_ocenjivanja = EXCLUDED.datum_ocenjivanja
            """, nativeQuery = true)
    int sacuvajIliIzmeni(
            @Param("receptId") Long receptId,
            @Param("korisnikId") String korisnikId,
            @Param("ocena") int ocena
    );
}
