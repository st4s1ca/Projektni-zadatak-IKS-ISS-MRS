
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.ProfilDTO;
import com.cuisinecruise.backend.service.ProfilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin(origins = "http://localhost:4200")
public class ProfilController {


    @Autowired
    private ProfilService profilService;

    @GetMapping("/{id}")
    public ResponseEntity<ProfilDTO> getById(@PathVariable String id) {

        Optional<ProfilDTO> profil = profilService.getById(id);

        if (profil.isPresent()) {
            return ResponseEntity.ok(profil.get());
        }

        return ResponseEntity.notFound().build();
    }
}
