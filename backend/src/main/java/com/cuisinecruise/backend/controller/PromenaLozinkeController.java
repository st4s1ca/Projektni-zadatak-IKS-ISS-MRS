
package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.PromenaLozinkeDTO;
import com.cuisinecruise.backend.service.PromenaLozinkeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/profiles/me/password")
public class PromenaLozinkeController {

    private final PromenaLozinkeService promenaLozinkeService;

    public PromenaLozinkeController(
            PromenaLozinkeService promenaLozinkeService) {

        this.promenaLozinkeService = promenaLozinkeService;
    }

    @PutMapping
    public ResponseEntity<?> promeniLozinku(
            @RequestBody(required = false) PromenaLozinkeDTO zahtev,
            Principal principal) {

        if (principal == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error",
                            "Potrebna je prijava korisnika."
                    ));
        }

        try {
            promenaLozinkeService.promeniLozinku(
                    principal.getName(),
                    zahtev
            );

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (UsernameNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error",
                            "Prijavljeni korisnik nije pronadjen."
                    ));
        }
    }
}
