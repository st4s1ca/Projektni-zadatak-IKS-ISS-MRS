
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.IzmenaReceptaDTO;
import com.cuisinecruise.backend.dto.KreiranjeReceptaDTO;
import com.cuisinecruise.backend.dto.ReceptPretragaDTO;
import com.cuisinecruise.backend.model.Recept;
import com.cuisinecruise.backend.service.ReceptService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.List;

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
    public ResponseEntity<Recept> getById(
            @PathVariable Long id) {

        return receptService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    @GetMapping("/search")
    public Page<ReceptPretragaDTO> searchRecipes(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "0") int page) {

        Pageable pageable = PageRequest.of(page, 12);

        return receptService.searchRecipes(query, pageable);
    }


    @PostMapping
    public ResponseEntity<Recept> kreirajRecept(
            @RequestBody KreiranjeReceptaDTO zahtev,
            Principal principal) {

        Recept noviRecept = receptService
                .kreirajRecept(zahtev, principal);

        URI lokacija = URI.create(
                "/api/recipes/" + noviRecept.getId()
        );

        return ResponseEntity
                .created(lokacija)
                .body(noviRecept);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Recept> izmeniRecept(
            @PathVariable Long id,
            @RequestBody IzmenaReceptaDTO zahtev,
            Principal principal) {

        Recept izmenjenRecept = receptService
                .izmeniRecept(id, zahtev, principal);

        return ResponseEntity.ok(izmenjenRecept);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisiRecept(
            @PathVariable Long id,
            Principal principal) {

        receptService.obrisiRecept(id, principal);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }
}
