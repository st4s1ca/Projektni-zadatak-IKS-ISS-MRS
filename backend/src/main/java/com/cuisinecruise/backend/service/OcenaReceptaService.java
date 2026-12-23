package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.OcenaRezimeDTO;
import com.cuisinecruise.backend.dto.OcenaStatistikaDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.OcenaReceptaRepository;
import com.cuisinecruise.backend.repository.ReceptRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Service
public class OcenaReceptaService {
    private final OcenaReceptaRepository ocenaRepository;
    private final ReceptRepository receptRepository;
    private final KorisnikRepository korisnikRepository;

    public OcenaReceptaService(
            OcenaReceptaRepository ocenaRepository,
            ReceptRepository receptRepository,
            KorisnikRepository korisnikRepository) {
        this.ocenaRepository = ocenaRepository;
        this.receptRepository = receptRepository;
        this.korisnikRepository = korisnikRepository;
    }

    @Transactional(readOnly = true)
    public OcenaRezimeDTO getRezime(Long receptId, Principal principal) {
        proveriRecept(receptId);

        List<OcenaStatistikaDTO> podaci =
                ocenaRepository.findStatistike(List.of(receptId));

        double prosecna = podaci.isEmpty() ? 0 :
                podaci.get(0).prosecnaOcena();
        long broj = podaci.isEmpty() ? 0 : podaci.get(0).brojOcena();

        Integer mojaOcena = null;
        if (principal != null && !"anonymousUser".equals(principal.getName())) {
            Optional<Korisnik> korisnik = korisnikRepository
                    .findByKorisnickoIme(principal.getName());
            if (korisnik.isPresent()) {
                mojaOcena = ocenaRepository
                        .findByReceptIdAndKorisnikId(receptId, korisnik.get().getId())
                        .map(o -> o.getOcena())
                        .orElse(null);
            }
        }

        return new OcenaRezimeDTO(
                Math.round(prosecna * 100.0) / 100.0,
                broj,
                mojaOcena
        );
    }

    @Transactional
    public OcenaRezimeDTO oceni(Long receptId, Integer ocena, Principal principal) {
        if (ocena == null || ocena < 1 || ocena > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ocena mora biti izmedju 1 i 5.");
        }
        if (principal == null || "anonymousUser".equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Potrebna je prijava.");
        }

        proveriRecept(receptId);

        Korisnik korisnik = korisnikRepository
                .findByKorisnickoIme(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Korisnik ne postoji."));

        ocenaRepository.sacuvajIliIzmeni(receptId, korisnik.getId(), ocena);
        return getRezime(receptId, principal);
    }

    private void proveriRecept(Long receptId) {
        if (receptId == null || !receptRepository.existsByIdAndModerisanFalse(receptId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Recept nije pronadjen.");
        }
    }
}
