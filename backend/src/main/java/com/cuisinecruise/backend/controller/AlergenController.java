package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.AlergenDTO;
import com.cuisinecruise.backend.dto.IzmenaAlergenaDTO;
import com.cuisinecruise.backend.service.AlergenService;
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
@RequestMapping("/api/admin/allergens")
public class AlergenController {

    @Autowired
    private AlergenService alergenService;

    @GetMapping
    public List<AlergenDTO> getAll() {
        return alergenService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlergenDTO> getById(@PathVariable long id) {
        return alergenService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AlergenDTO> dodajAlergen(
            @RequestBody IzmenaAlergenaDTO zahtev) {
        AlergenDTO alergen = alergenService.dodajAlergen(zahtev);

        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(alergen.id())
                .toUri();

        return ResponseEntity.created(lokacija).body(alergen);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlergenDTO> izmeniAlergen(
            @PathVariable long id,
            @RequestBody IzmenaAlergenaDTO zahtev) {
        return alergenService.izmeniAlergen(id, zahtev)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisiAlergen(@PathVariable long id) {
        if (!alergenService.obrisiAlergen(id)) {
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
                        "Naziv već postoji"));
    }
}
