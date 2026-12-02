
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.IzmenaProfilaDTO;
import com.cuisinecruise.backend.dto.ProfilDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.service.ProfilService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin(origins = "http://localhost:4200")
public class ProfilController {

    @Autowired
    private ProfilService profilService;

    @Autowired
    private KorisnikRepository korisnikRepository;

    @GetMapping("/{id}")
    public ResponseEntity<ProfilDTO> getById(
            @PathVariable String id) {

        return profilService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/me")
    public ResponseEntity<?> izmeniMojProfil(
            @RequestBody IzmenaProfilaDTO izmena) {

        Optional<Korisnik> marko =
                korisnikRepository.findByKorisnickoIme("marko");

        if (marko.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            Optional<ProfilDTO> rezultat =
                    profilService.izmeniProfil(
                            marko.get().getId(),
                            izmena
                    );

            if (rezultat.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(rezultat.get());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
