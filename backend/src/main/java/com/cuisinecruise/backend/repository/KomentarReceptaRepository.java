package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.KomentarRecepta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KomentarReceptaRepository extends JpaRepository<KomentarRecepta, Long> {
    List<KomentarRecepta> findByReceptIdOrderByDatumKreiranjaAscIdAsc(Long receptId);
}
