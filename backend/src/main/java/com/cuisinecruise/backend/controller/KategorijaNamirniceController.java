package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.IzmenaKategorijeNamirniceDTO;
import com.cuisinecruise.backend.dto.KategorijaNamirniceDTO;
import com.cuisinecruise.backend.service.KategorijaNamirniceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/ingredient-categories")
public class KategorijaNamirniceController {

    @Autowired
    private KategorijaNamirniceService kategorijaService;

    @GetMapping
    public List<KategorijaNamirniceDTO> getAll() {
        return kategorijaService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<KategorijaNamirniceDTO> getById(@PathVariable long id) {
        return kategorijaService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<KategorijaNamirniceDTO> dodajKategoriju(
            @RequestBody IzmenaKategorijeNamirniceDTO zahtev) {
        KategorijaNamirniceDTO kategorija = kategorijaService.dodajKategoriju(zahtev);

        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(kategorija.id())
                .toUri();

        return ResponseEntity.created(lokacija).body(kategorija);
    }

    @PutMapping("/{id}")
    public ResponseEntity<KategorijaNamirniceDTO> izmeniKategoriju(
            @PathVariable long id,
            @RequestBody IzmenaKategorijeNamirniceDTO zahtev) {
        return kategorijaService.izmeniKategoriju(id, zahtev)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisiKategoriju(@PathVariable long id) {
        if (!kategorijaService.obrisiKategoriju(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> neispravanZahtev(
            IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> konflikt() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error",
                        "Naziv već postoji ili kategoriju koriste postojeće namirnice."));
    }
}