package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.KorisnickaNamirnicaDTO;
import com.cuisinecruise.backend.dto.KorisnickaNamirnicaZahtevDTO;
import com.cuisinecruise.backend.service.KorisnickaNamirnicaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/pantry")
public class KorisnickaNamirnicaController {
    private final KorisnickaNamirnicaService servis;

    public KorisnickaNamirnicaController(KorisnickaNamirnicaService servis) {
        this.servis = servis;
    }

    @GetMapping
    public List<KorisnickaNamirnicaDTO> moje(Principal principal) {
        return servis.moje(principal);
    }

    @PostMapping
    public ResponseEntity<KorisnickaNamirnicaDTO> dodaj(@RequestBody KorisnickaNamirnicaZahtevDTO zahtev,
                                                        Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servis.dodaj(zahtev, principal));
    }

    @PutMapping("/{id}")
    public KorisnickaNamirnicaDTO izmeni(@PathVariable Long id,
                                         @RequestBody KorisnickaNamirnicaZahtevDTO zahtev,
                                         Principal principal) {
        return servis.izmeni(id, zahtev, principal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void obrisi(@PathVariable Long id, Principal principal) {
        servis.obrisi(id, principal);
    }
}
