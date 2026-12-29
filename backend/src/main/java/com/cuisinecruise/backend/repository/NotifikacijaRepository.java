package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.Notifikacija;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotifikacijaRepository
        extends JpaRepository<Notifikacija, Long> {

    List<Notifikacija> findByPrimalacIdOrderByDatumDescIdDesc(
            String primalacId);

    List<Notifikacija> findByPosiljalacIdAndSistemskaFalseOrderByDatumDescIdDesc(
            String posiljalacId);

    Optional<Notifikacija> findByIdAndPrimalacId(
            Long id, String primalacId);

    long countByPrimalacIdAndProcitanaFalse(String primalacId);
}