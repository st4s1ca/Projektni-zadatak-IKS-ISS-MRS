package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.TipJelaDTO;
import com.cuisinecruise.backend.dto.IzmenaTipaJelaDTO;
import com.cuisinecruise.backend.service.TipJelaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dish-types")
public class TipJelaController {

    @Autowired
    private TipJelaService tipJelaService;

    @GetMapping
    public List<TipJelaDTO> getAll() {
        return tipJelaService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipJelaDTO> getById(
            @PathVariable long id) {

        return ResponseEntity.of(
                tipJelaService.getById(id)
        );
    }

    @PostMapping
    public ResponseEntity<TipJelaDTO> add(
            @RequestBody IzmenaTipaJelaDTO zahtev) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(tipJelaService.dodajTipJela(zahtev));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipJelaDTO> update(
            @PathVariable long id,
            @RequestBody IzmenaTipaJelaDTO zahtev) {

        try {
            return ResponseEntity.of(
                    tipJelaService.izmeniTipJela(id, zahtev)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {

        if (tipJelaService.obrisiTipJela(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}