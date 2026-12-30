package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.NovaPrijavaSadrzajaDTO;
import com.cuisinecruise.backend.dto.PrijavaSadrzajaDTO;
import com.cuisinecruise.backend.model.FotografijaKomentara;
import com.cuisinecruise.backend.model.KomentarRecepta;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.model.PrijavaSadrzaja;
import com.cuisinecruise.backend.model.StatusPrijave;
import com.cuisinecruise.backend.repository.FotografijaKomentaraRepository;
import com.cuisinecruise.backend.repository.KomentarReceptaRepository;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.PrijavaSadrzajaRepository;
import com.cuisinecruise.backend.repository.ReceptRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@Service
public class PrijavaSadrzajaService {

    private final PrijavaSadrzajaRepository prijave;
    private final ReceptRepository recepti;
    private final KomentarReceptaRepository komentari;
    private final FotografijaKomentaraRepository fotografije;
    private final KorisnikRepository korisnici;
    private final NotifikacijaService notifikacijaService;


    public PrijavaSadrzajaService(PrijavaSadrzajaRepository prijave,
                                 ReceptRepository recepti,
                                 KomentarReceptaRepository komentari,
                                 FotografijaKomentaraRepository fotografije,
                                 KorisnikRepository korisnici, NotifikacijaService notifikacijaService) {
        this.prijave = prijave;
        this.recepti = recepti;
        this.komentari = komentari;
        this.fotografije = fotografije;
        this.korisnici = korisnici;
        this.notifikacijaService = notifikacijaService;
    }

    @Transactional
    public PrijavaSadrzajaDTO podnesi(NovaPrijavaSadrzajaDTO zahtev, Principal principal) {

        if (principal == null || principal.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Prijava je dostupna samo prijavljenim korisnicima.");
        }

        if (zahtev == null || zahtev.tipSadrzaja() == null || zahtev.sadrzajId() == null || zahtev.sadrzajId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Izaberi tip i ID sadrzaja.");
        }

        String razlog = zahtev.razlog() == null ? "" : zahtev.razlog().strip();

        if (razlog.length() < 5 || razlog.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Razlog prijave mora imati od 5 do 1000 karaktera.");
        }

        Korisnik podnosilac = prijavljeniKorisnik(principal);

        proveriPostojanjeSadrzaja(zahtev);

        PrijavaSadrzaja prijava = new PrijavaSadrzaja(zahtev.tipSadrzaja(), zahtev.sadrzajId(), razlog, podnosilac.getId());

        PrijavaSadrzaja sacuvanaPrijava = prijave.save(prijava);

        String tip = switch (zahtev.tipSadrzaja()) {
            case RECEPT -> "recipe";
            case KOMENTAR -> "comment";
            case FOTOGRAFIJA -> "photo";
        };

        String poruka = "Report #" + sacuvanaPrijava.getId() + " for " + tip + " #" + zahtev.sadrzajId() + " is awaiting review.\nReason: " + razlog;

        notifikacijaService.kreirajNotifikaciju(podnosilac.getKorisnickoIme(), "admin", "New content report", poruka);

        return PrijavaSadrzajaDTO.from(sacuvanaPrijava);
    }

    @Transactional(readOnly = true)
    public List<PrijavaSadrzajaDTO> moje(Principal principal) {
        Korisnik korisnik = prijavljeniKorisnik(principal);
        return prijave.findByPodnosilacIdOrderByDatumPodnosenjaDescIdDesc(korisnik.getId())
                .stream().map(PrijavaSadrzajaDTO::from).toList();
    }

    @Transactional
    public PrijavaSadrzajaDTO povuci(Long id, Principal principal) {
        Korisnik korisnik = prijavljeniKorisnik(principal);
        PrijavaSadrzaja prijava = prijave.findZakljucano(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Prijava nije pronadjena."));
        // Vracamo 404 i kada je tudja, da ne otkrivamo tudje prijave.
        if (!prijava.getPodnosilacId().equals(korisnik.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Prijava nije pronadjena.");
        }
        if (prijava.getStatus() != StatusPrijave.NOVA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Moguce je povuci samo prijavu sa statusom NOVA.");
        }
        prijava.povuci();
        return PrijavaSadrzajaDTO.from(prijava);
    }

    private Korisnik prijavljeniKorisnik(Principal principal) {
        if (principal == null || principal.getName() == null ||
                "anonymousUser".equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Morate biti prijavljeni.");
        }
        return korisnici.findByKorisnickoIme(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Prijavljeni korisnik nije pronadjen."));
    }

    private void proveriPostojanjeSadrzaja(NovaPrijavaSadrzajaDTO zahtev) {
        Long id = zahtev.sadrzajId();
        switch (zahtev.tipSadrzaja()) {
            case RECEPT -> {
                if (!recepti.existsByIdAndModerisanFalse(id)) {
                    throw nePostoji();
                }
            }
            case KOMENTAR -> {
                KomentarRecepta komentar = komentari.findById(id).orElseThrow(this::nePostoji);
                if (komentar.isObrisan() ||
                        !recepti.existsByIdAndModerisanFalse(komentar.getReceptId())) {
                    throw nePostoji();
                }
            }
            case FOTOGRAFIJA -> {
                FotografijaKomentara fotografija = fotografije.findById(id).orElseThrow(this::nePostoji);
                KomentarRecepta komentar = komentari.findById(fotografija.getKomentarId())
                        .orElseThrow(this::nePostoji);
                if (komentar.isObrisan() ||
                        !recepti.existsByIdAndModerisanFalse(komentar.getReceptId())) {
                    throw nePostoji();
                }
            }
        }
    }

    private ResponseStatusException nePostoji() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Prijavljeni sadrzaj ne postoji ili je obrisan.");
    }
}
