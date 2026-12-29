package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.KorisnickaNamirnicaDTO;
import com.cuisinecruise.backend.dto.KorisnickaNamirnicaZahtevDTO;
import com.cuisinecruise.backend.model.*;
import com.cuisinecruise.backend.repository.KorisnickaNamirnicaRepository;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.NamirnicaRepository;
import com.cuisinecruise.backend.repository.NotifikacijaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class KorisnickaNamirnicaService {
    private static final ZoneId APP_ZONE = ZoneId.of("Europe/Belgrade");
    private static final String REMINDER_TITLE = "Pantry expiry reminder";

    private final KorisnickaNamirnicaRepository stavke;
    private final NamirnicaRepository katalog;
    private final KorisnikRepository korisnici;
    private final NotifikacijaRepository notifikacije;

    public KorisnickaNamirnicaService(KorisnickaNamirnicaRepository stavke,
                                     NamirnicaRepository katalog,
                                     KorisnikRepository korisnici,
                                     NotifikacijaRepository notifikacije) {
        this.stavke = stavke;
        this.katalog = katalog;
        this.korisnici = korisnici;
        this.notifikacije = notifikacije;
    }

    @Transactional(readOnly = true)
    public List<KorisnickaNamirnicaDTO> moje(Principal principal) {
        String id = korisnikId(principal);
        return stavke.findByKorisnikIdOrderByIdDesc(id).stream().map(this::dto).toList();
    }

    @Transactional
    public KorisnickaNamirnicaDTO dodaj(KorisnickaNamirnicaZahtevDTO zahtev, Principal principal) {
        String id = korisnikId(principal);
        KorisnickaNamirnica stavka = new KorisnickaNamirnica();
        stavka.setKorisnikId(id);
        primeni(stavka, zahtev);
        stavke.save(stavka);
        podsetiAkoJePotrebno(stavka, danas());
        return dto(stavka);
    }

    @Transactional
    public KorisnickaNamirnicaDTO izmeni(Long id, KorisnickaNamirnicaZahtevDTO zahtev, Principal principal) {
        String korisnikId = korisnikId(principal);
        KorisnickaNamirnica stavka = stavke.findByIdAndKorisnikId(id, korisnikId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pantry item not found."));
        LocalDate prethodniRok = stavka.getDatumIsteka();
        primeni(stavka, zahtev);
        if (prethodniRok == null ? stavka.getDatumIsteka() != null
                : !prethodniRok.equals(stavka.getDatumIsteka())) {
            stavka.setObavestenoZaRok(null);
        }
        stavke.save(stavka);
        podsetiAkoJePotrebno(stavka, danas());
        return dto(stavka);
    }

    @Transactional
    public void obrisi(Long id, Principal principal) {
        String korisnikId = korisnikId(principal);
        KorisnickaNamirnica stavka = stavke.findByIdAndKorisnikId(id, korisnikId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pantry item not found."));
        stavke.delete(stavka);
    }


    @Scheduled(initialDelay = 15000, fixedDelay = 3600000)
    @Transactional
    public void proveriRokove() {
        LocalDate danas = danas();
        for (KorisnickaNamirnica stavka :
                stavke.findByDatumIstekaBetweenAndObavestenoZaRokIsNull(danas, danas.plusDays(7))) {
            podsetiAkoJePotrebno(stavka, danas);
        }
    }

    private void primeni(KorisnickaNamirnica stavka, KorisnickaNamirnicaZahtevDTO zahtev) {
        if (zahtev == null || zahtev.namirnicaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an ingredient from the list.");
        }
        Namirnica namirnica = katalog.findById(zahtev.namirnicaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingredient not found."));
        String brend = zahtev.brend() == null ? null : zahtev.brend().trim();
        if (brend != null && brend.length() > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand must be at most 120 characters.");
        }
        if (brend != null && brend.isEmpty()) brend = null;

        BigDecimal kolicina = zahtev.kolicina();
        if (kolicina == null) {
            if (zahtev.jedinica() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unit requires a quantity.");
            }
        } else {
            if (kolicina.compareTo(BigDecimal.ZERO) <= 0 || kolicina.precision() - kolicina.scale() > 9 || kolicina.scale() > 3) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a positive quantity with at most 3 decimal places.");
            }
            if (zahtev.jedinica() == null ||
                    !namirnica.getJedinicaMere().dozvoljeneJedinice().contains(zahtev.jedinica())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select a unit allowed for this ingredient.");
            }
        }
        stavka.setNamirnica(namirnica);
        stavka.setBrend(brend);
        stavka.setKolicina(kolicina);
        stavka.setJedinica(zahtev.jedinica());
        stavka.setDatumIsteka(zahtev.datumIsteka());
    }

    private void podsetiAkoJePotrebno(KorisnickaNamirnica stavka, LocalDate danas) {
        LocalDate rok = stavka.getDatumIsteka();
        if (rok == null || stavka.getObavestenoZaRok() != null || rok.isBefore(danas)
                || rok.isAfter(danas.plusDays(7))) return;
        long preostalo = ChronoUnit.DAYS.between(danas, rok);
        String dodatak = preostalo == 0 ? "today" :
                preostalo == 1 ? "tomorrow" : "in " + preostalo + " days";
        String opis = "Your pantry item '" + stavka.getNamirnica().getNaziv() + "'" +
                (stavka.getBrend() == null ? "" : " (" + stavka.getBrend() + ")") +
                " expires " + dodatak + " (" + rok + ").";
        // Reuse the existing notifications inbox. A self-referenced sender ID avoids
        // creating a fake, login-capable system account in the users table.
        notifikacije.save(Notifikacija.sistemska(stavka.getKorisnikId(), REMINDER_TITLE, opis));
        stavka.setObavestenoZaRok(rok);
        stavke.save(stavka);
    }

    private String korisnikId(Principal principal) {
        if (principal == null || principal.getName() == null ||
                "anonymousUser".equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to manage your pantry.");
        }
        return korisnici.findByKorisnickoIme(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED))
                .getId();
    }

    private static LocalDate danas() { return LocalDate.now(APP_ZONE); }

    private KorisnickaNamirnicaDTO dto(KorisnickaNamirnica stavka) {
        Namirnica namirnica = stavka.getNamirnica();
        return new KorisnickaNamirnicaDTO(stavka.getId(), namirnica.getId(),
                namirnica.getNaziv(), namirnica.getTip(), namirnica.isKolicinaOpciona(),
                namirnica.getJedinicaMere().dozvoljeneJedinice(),
                stavka.getBrend(), stavka.getKolicina(), stavka.getJedinica(), stavka.getDatumIsteka());
    }
}
