package com.cuisinecruise.backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cuisinecruise.backend.model.Recept;
import com.cuisinecruise.backend.repository.ReceptRepository;

@Service
public class ReceptService {

    private final ReceptRepository receptRepository;

    public ReceptService(ReceptRepository receptRepository) {
        this.receptRepository = receptRepository;
    }

    public List<Recept> getAll() {
        return receptRepository.findAll();
    }

    public Optional<Recept> getById(Long id) {
        return receptRepository.findById(id);
    }
}