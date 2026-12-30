package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.KategorijaNamirnice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KategorijaNamirniceRepository extends JpaRepository<KategorijaNamirnice, Long> {

    @Query("SELECT COUNT(c) FROM KategorijaNamirnice c WHERE LOWER(TRIM(c.nazivKategorije)) = LOWER(:name)")
    long countMatchingNames(@Param("name") String name);
}