
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.IzmenaReceptaDTO;
import com.cuisinecruise.backend.dto.KreiranjeReceptaDTO;
import com.cuisinecruise.backend.dto.ReceptDetaljiDTO;
import com.cuisinecruise.backend.dto.ReceptPretragaDTO;
import com.cuisinecruise.backend.model.Recept;
import com.cuisinecruise.backend.service.ReceptMediaStorage.Fajlovi;
import com.cuisinecruise.backend.service.ReceptService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "http://localhost:4200")
public class ReceptController {

    private final ReceptService receptService;

    public ReceptController(ReceptService receptService) {
        this.receptService = receptService;
    }

    @GetMapping
    public List<Recept> getAll(@RequestParam(required = false) String autorId) {
        return autorId == null ? receptService.getAll() : receptService.getByAuthorId(autorId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReceptDetaljiDTO> getById(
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


    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReceptDetaljiDTO> kreirajRecept(
            @RequestBody KreiranjeReceptaDTO zahtev,
            Principal principal) {
        return kreirajSaMedijima(zahtev, null, null, null, principal);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReceptDetaljiDTO> kreirajSaMedijima(
            @RequestPart("recept") KreiranjeReceptaDTO zahtev,
            @RequestPart(value = "glavna", required = false) MultipartFile glavna,
            @RequestPart(value = "fotografije", required = false) List<MultipartFile> fotografije,
            @RequestPart(value = "video", required = false) MultipartFile video,
            Principal principal) {
        ReceptDetaljiDTO noviRecept = receptService
                .kreirajRecept(zahtev, new Fajlovi(glavna, fotografije, video), principal);

        URI lokacija = URI.create(
                "/api/recipes/" + noviRecept.id()
        );

        return ResponseEntity
                .created(lokacija)
                .body(noviRecept);
    }


    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReceptDetaljiDTO> izmeniRecept(
            @PathVariable Long id,
            @RequestBody IzmenaReceptaDTO zahtev,
            Principal principal) {
        return izmeniSaMedijima(id, zahtev, null, null, null, principal);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReceptDetaljiDTO> izmeniSaMedijima(
            @PathVariable Long id,
            @RequestPart("recept") IzmenaReceptaDTO zahtev,
            @RequestPart(value = "glavna", required = false) MultipartFile glavna,
            @RequestPart(value = "fotografije", required = false) List<MultipartFile> fotografije,
            @RequestPart(value = "video", required = false) MultipartFile video,
            Principal principal) {
        ReceptDetaljiDTO izmenjenRecept = receptService
                .izmeniRecept(id, zahtev, new Fajlovi(glavna, fotografije, video), principal);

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

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> greskaRecepta(ResponseStatusException ex) {
        String poruka = ex.getReason() != null ? ex.getReason() : "Neispravan zahtev.";
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", poruka));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> neispravanFormat() {
        return ResponseEntity.badRequest().body(Map.of("message",
                "Neispravan format podataka recepta. Proverite količine i merne jedinice."));
    }
}
