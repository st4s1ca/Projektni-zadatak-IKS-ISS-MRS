package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.NovaPrijavaSadrzajaDTO;
import com.cuisinecruise.backend.dto.ObavestenjePrijaveDTO;
import com.cuisinecruise.backend.service.ObavestenjePrijaveService;
import com.cuisinecruise.backend.dto.PrijavaSadrzajaDTO;
import com.cuisinecruise.backend.service.PrijavaSadrzajaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class PrijavaSadrzajaController {
    private final PrijavaSadrzajaService service;
    private final ObavestenjePrijaveService obavestenja;

    public PrijavaSadrzajaController(PrijavaSadrzajaService service,
                                     ObavestenjePrijaveService obavestenja) {
        this.service = service;
        this.obavestenja = obavestenja;
    }

    @GetMapping("/me/notifications")
    public List<ObavestenjePrijaveDTO> obavestenja(Principal principal) {
        return obavestenja.moja(principal);
    }

    @GetMapping("/me")
    public List<PrijavaSadrzajaDTO> moje(Principal principal) {
        return service.moje(principal);
    }

    @PatchMapping("/{id}/withdraw")
    public PrijavaSadrzajaDTO povuci(@PathVariable Long id, Principal principal) {
        return service.povuci(id, principal);
    }

    @PostMapping
    public ResponseEntity<PrijavaSadrzajaDTO> podnesi(@RequestBody NovaPrijavaSadrzajaDTO zahtev,
                                                       Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.podnesi(zahtev, principal));
    }
}
