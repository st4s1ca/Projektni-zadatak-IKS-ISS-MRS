
package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.Recept;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReceptRepository extends JpaRepository<Recept, Long> {

    long countByAutorId(String autorId);
    long countByAutorIdAndModerisanFalse(String autorId);
    List<Recept> findByAutorIdAndModerisanFalse(String autorId);
    List<Recept> findByModerisanFalse();
    Optional<Recept> findByIdAndModerisanFalse(Long id);
    boolean existsByIdAndModerisanFalse(Long id);
    Page<Recept> findByModerisanFalse(Pageable pageable);
    Page<Recept> findByNazivContainingIgnoreCaseAndModerisanFalse(String naziv, Pageable pageable);
}
