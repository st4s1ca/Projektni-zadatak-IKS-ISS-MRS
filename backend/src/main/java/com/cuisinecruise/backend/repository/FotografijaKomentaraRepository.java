package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.FotografijaKomentara;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FotografijaKomentaraRepository extends JpaRepository<FotografijaKomentara, Long> {
    List<FotografijaKomentara> findByKomentarIdIn(Collection<Long> ids);
    List<FotografijaKomentara> findByKomentarId(Long komentarId);
    long countByKomentarId(Long komentarId);
    Optional<FotografijaKomentara> findByIdAndKomentarId(Long id, Long komentarId);
}
