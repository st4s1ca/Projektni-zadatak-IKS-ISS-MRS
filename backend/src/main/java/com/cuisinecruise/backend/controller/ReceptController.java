package com.cuisinecruise.backend.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cuisinecruise.backend.model.Recept;
import com.cuisinecruise.backend.service.ReceptService;
import com.cuisinecruise.backend.dto.ReceptPretragaDTO;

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

    @GetMapping("/search")
    public Page<ReceptPretragaDTO> searchRecipes(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "0") int page) {

        Pageable pageable = PageRequest.of(page, 12);

        return receptService.searchRecipes(query, pageable);
    }
}