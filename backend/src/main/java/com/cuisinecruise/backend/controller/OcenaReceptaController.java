package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.OcenaRezimeDTO;
import com.cuisinecruise.backend.dto.OcenaZahtevDTO;
import com.cuisinecruise.backend.service.OcenaReceptaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/recipes/{receptId}/ratings")
public class OcenaReceptaController {
    private final OcenaReceptaService ocenaService;

    public OcenaReceptaController(OcenaReceptaService ocenaService) {
        this.ocenaService = ocenaService;
    }

    @GetMapping
    public OcenaRezimeDTO getRezime(@PathVariable Long receptId, Principal principal) {
        return ocenaService.getRezime(receptId, principal);
    }

    @PutMapping("/me")
    public OcenaRezimeDTO oceni(
            @PathVariable Long receptId,
            @RequestBody OcenaZahtevDTO zahtev,
            Principal principal) {
        return ocenaService.oceni(receptId, zahtev.ocena(), principal);
    }
}
