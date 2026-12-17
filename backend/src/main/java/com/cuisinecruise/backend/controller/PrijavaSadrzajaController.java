package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.NovaPrijavaSadrzajaDTO;
import com.cuisinecruise.backend.dto.PrijavaSadrzajaDTO;
import com.cuisinecruise.backend.service.PrijavaSadrzajaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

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
}
