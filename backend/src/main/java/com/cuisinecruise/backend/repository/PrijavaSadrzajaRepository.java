package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.PrijavaSadrzaja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface PrijavaSadrzajaRepository extends JpaRepository<PrijavaSadrzaja, Long> {
    List<PrijavaSadrzaja> findByPodnosilacIdOrderByDatumPodnosenjaDescIdDesc(String podnosilacId);
    List<PrijavaSadrzaja> findAllByOrderByDatumPodnosenjaDescIdDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PrijavaSadrzaja p where p.id = :id")
    Optional<PrijavaSadrzaja> findZakljucano(@Param("id") Long id);
}
