package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.PredlogKategorijeDTO;
import com.cuisinecruise.backend.service.PredlogKategorijeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/category-suggestions")
public class KorisnickiPredlogKategorijeController {

    private final PredlogKategorijeService predlogService;

    public KorisnickiPredlogKategorijeController(PredlogKategorijeService predlogService) {
        this.predlogService = predlogService;
    }

    public record ZahtevZaPredlog(Long ingredientId, String proposedName, String explanation) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PredlogKategorijeDTO posaljiPredlog(@RequestBody ZahtevZaPredlog zahtev, Principal principal) {
        return predlogService.submitSuggestion(zahtev.ingredientId(), zahtev.proposedName(), zahtev.explanation(), principal.getName());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> obradiGresku(ResponseStatusException greska) {

        String poruka = greska.getReason() == null ? "Could not submit suggestion." : greska.getReason();

        return ResponseEntity.status(greska.getStatusCode()).body(Map.of("message", poruka));
    }
}