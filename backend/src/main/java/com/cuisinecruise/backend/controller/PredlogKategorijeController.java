package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.PredlogKategorijeDTO;
import com.cuisinecruise.backend.service.PredlogKategorijeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/category-suggestions")
public class PredlogKategorijeController {

    @Autowired
    private PredlogKategorijeService predlogService;

    @GetMapping
    public ResponseEntity<List<PredlogKategorijeDTO>> getAll() {

        return ResponseEntity.ok(predlogService.getAll());
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<PredlogKategorijeDTO> prihvatiPredlog(@PathVariable long id, Principal principal) {
        return ResponseEntity.ok(predlogService.prihvatiPredlog(id, principal.getName()));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<PredlogKategorijeDTO> odbijPredlog(@PathVariable long id, Principal principal) {
        return ResponseEntity.ok(predlogService.odbijPredlog(id, principal.getName()));
    }

    @PutMapping("/{id}/alternative/{categoryId}")
    public ResponseEntity<PredlogKategorijeDTO> predloziAlternativu(@PathVariable long id, @PathVariable long categoryId, Principal principal) {
        return ResponseEntity.ok(predlogService.predloziAlternativu(id, categoryId, principal.getName()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleStatusException(
            ResponseStatusException ex) {

        String message = ex.getReason() != null
                ? ex.getReason()
                : "Došlo je do greške.";

        return ResponseEntity.status(ex.getStatusCode())
                .body(Map.of("message", message));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseException(
            DataIntegrityViolationException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "message",
                        "Izmena nije moguća zbog konflikta u bazi."
                ));
    }
}