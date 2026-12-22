package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.SastojakRecepta;
import com.cuisinecruise.backend.model.SastojakReceptaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SastojakReceptaRepository
        extends JpaRepository<SastojakRecepta, SastojakReceptaId> {

    @Query("""
            select s from SastojakRecepta s
            join fetch s.namirnica n
            left join fetch n.alergeni
            where s.recept.id = :receptId
            order by n.naziv
            """)
    List<SastojakRecepta> findByReceptId(@Param("receptId") Long receptId);
}
