
package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.Recept;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceptRepository extends JpaRepository<Recept, Long> {

    long countByAutorId(String autorId);

    Page<Recept> findByNazivContainingIgnoreCase(String naziv, Pageable pageable);
}
