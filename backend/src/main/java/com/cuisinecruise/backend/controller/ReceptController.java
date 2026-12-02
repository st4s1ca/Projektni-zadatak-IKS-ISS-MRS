package com.cuisinecruise.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cuisinecruise.backend.model.Recept;
import com.cuisinecruise.backend.service.ReceptService;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "http://localhost:4200")
public class ReceptController {

    private final ReceptService receptService;

    public ReceptController(ReceptService receptService) {
        this.receptService = receptService;
    }

    @GetMapping
    public List<Recept> getAll() {
        return receptService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recept> getById(@PathVariable Long id) {
        return receptService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}