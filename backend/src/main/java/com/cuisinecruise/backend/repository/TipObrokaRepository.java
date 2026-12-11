package com.cuisinecruise.backend.repository;

import com.cuisinecruise.backend.model.TipObroka;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipObrokaRepository
        extends JpaRepository<TipObroka, Long> {
}