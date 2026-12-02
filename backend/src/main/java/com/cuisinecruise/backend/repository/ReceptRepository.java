package com.cuisinecruise.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.cuisinecruise.backend.model.Recept;

public interface ReceptRepository extends JpaRepository<Recept, Long> {

}