package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.TipIshraneDTO;
import com.cuisinecruise.backend.dto.IzmenaTipaIshraneDTO;
import com.cuisinecruise.backend.service.TipIshraneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/diet-types")
public class TipIshraneController {

    @Autowired
    private TipIshraneService tipIshraneService;

    @GetMapping
    public List<TipIshraneDTO> getAll() {
        return tipIshraneService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipIshraneDTO> getById(
            @PathVariable long id) {

        return ResponseEntity.of(
                tipIshraneService.getById(id)
        );
    }

    @PostMapping
    public ResponseEntity<TipIshraneDTO> add(
            @RequestBody IzmenaTipaIshraneDTO zahtev) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(tipIshraneService.dodajTipIshrane(zahtev));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipIshraneDTO> update(
            @PathVariable long id,
            @RequestBody IzmenaTipaIshraneDTO zahtev) {

        try {
            return ResponseEntity.of(
                    tipIshraneService.izmeniTipIshrane(id, zahtev)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {

        if (tipIshraneService.obrisiTipIshrane(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}