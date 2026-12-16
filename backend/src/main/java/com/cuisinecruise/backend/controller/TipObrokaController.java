package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.TipObrokaDTO;
import com.cuisinecruise.backend.dto.IzmenaTipaObrokaDTO;
import com.cuisinecruise.backend.service.TipObrokaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/meal-types")
public class TipObrokaController {

    @Autowired
    private TipObrokaService tipObrokaService;

    @GetMapping
    public List<TipObrokaDTO> getAll() {
        return tipObrokaService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipObrokaDTO> getById(
            @PathVariable long id) {

        return ResponseEntity.of(
                tipObrokaService.getById(id)
        );
    }

    @PostMapping
    public ResponseEntity<TipObrokaDTO> add(
            @RequestBody IzmenaTipaObrokaDTO zahtev) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(tipObrokaService.dodajTipObroka(zahtev));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipObrokaDTO> update(
            @PathVariable long id,
            @RequestBody IzmenaTipaObrokaDTO zahtev) {

        try {
            return ResponseEntity.of(
                    tipObrokaService.izmeniTipObroka(id, zahtev)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {

        if (tipObrokaService.obrisiTipObroka(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}