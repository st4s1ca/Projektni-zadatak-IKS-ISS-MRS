
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.IzmenaProfilaDTO;
import com.cuisinecruise.backend.dto.ProfilDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.service.ProfilService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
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

        Optional<ProfilDTO> profil =
                profilService.getById(id);

        if (profil.isPresent()) {
            return ResponseEntity.ok(profil.get());
        }

        return ResponseEntity.notFound().build();
    }

    @PutMapping("/me")
    public ResponseEntity<?> izmeniMojProfil(
            @RequestBody IzmenaProfilaDTO izmena,
            Principal principal) {

        if (principal == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        Optional<Korisnik> korisnik =
                korisnikRepository.findByKorisnickoIme(
                        principal.getName()
                );

        if (korisnik.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        try {
            Optional<ProfilDTO> rezultat =
                    profilService.izmeniProfil(
                            korisnik.get().getId(),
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
