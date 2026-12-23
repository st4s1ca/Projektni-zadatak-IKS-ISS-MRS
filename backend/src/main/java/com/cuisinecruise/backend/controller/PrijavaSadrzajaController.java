package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.NovaPrijavaSadrzajaDTO;
import com.cuisinecruise.backend.dto.PrijavaSadrzajaDTO;
import com.cuisinecruise.backend.service.PrijavaSadrzajaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class PrijavaSadrzajaController {
    private final PrijavaSadrzajaService service;

    public PrijavaSadrzajaController(PrijavaSadrzajaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PrijavaSadrzajaDTO> podnesi(@RequestBody NovaPrijavaSadrzajaDTO zahtev,
                                                       Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.podnesi(zahtev, principal));
    }

    @GetMapping("/me")
    public List<PrijavaSadrzajaDTO> moje(Principal principal) {
        return service.moje(principal);
    }

    @PatchMapping("/{id}/withdraw")
    public PrijavaSadrzajaDTO povuci(
            @PathVariable Long id,
            Principal principal) {

        System.out.println("WITHDRAW ENDPOINT POGODJEN: " + id);

        return service.povuci(id, principal);
    }
}
