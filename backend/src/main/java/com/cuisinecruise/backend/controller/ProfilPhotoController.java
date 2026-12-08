
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.ProfilDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.service.ProfilService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin(origins = "http://localhost:4200")
public class ProfilPhotoController {

    @Autowired
    private ProfilService profilService;

    @Autowired
    private KorisnikRepository korisnikRepository;

    @PostMapping(
            value = "/me/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> postaviFotografiju(
            @RequestParam("file") MultipartFile file,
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
                    profilService.sacuvajFotografiju(
                            korisnik.get().getId(),
                            file
                    );

            if (rezultat.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(rezultat.get());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (IOException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error",
                            "Greska prilikom cuvanja fotografije."
                    ));
        }
    }
}
