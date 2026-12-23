package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.ObavestenjePrijaveDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.ObavestenjePrijaveRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.util.List;

@Service
public class ObavestenjePrijaveService {
    private final ObavestenjePrijaveRepository obavestenja;
    private final KorisnikRepository korisnici;

    public ObavestenjePrijaveService(ObavestenjePrijaveRepository obavestenja,
                                     KorisnikRepository korisnici) {
        this.obavestenja = obavestenja;
        this.korisnici = korisnici;
    }

    @Transactional(readOnly = true)
    public List<ObavestenjePrijaveDTO> moja(Principal principal) {
        if (principal == null || principal.getName() == null ||
                "anonymousUser".equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        Korisnik korisnik = korisnici.findByKorisnickoIme(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return obavestenja.findByKorisnikIdOrderByDatumKreiranjaDescIdDesc(korisnik.getId())
                .stream().map(ObavestenjePrijaveDTO::from).toList();
    }
}
