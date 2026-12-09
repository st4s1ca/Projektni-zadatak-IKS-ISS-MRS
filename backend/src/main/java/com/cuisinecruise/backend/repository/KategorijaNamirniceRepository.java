package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.KategorijaNamirnice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KategorijaNamirniceRepository
        extends JpaRepository<KategorijaNamirnice, Long> {
}