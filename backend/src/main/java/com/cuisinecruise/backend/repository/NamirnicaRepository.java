package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.Namirnica;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NamirnicaRepository extends JpaRepository<Namirnica, Long> {

    @EntityGraph(attributePaths = {"kategorija", "alergeni"})
    List<Namirnica> findByNazivContainingIgnoreCaseOrderByNazivAsc(String naziv);
}
