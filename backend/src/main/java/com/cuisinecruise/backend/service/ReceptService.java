
package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.IzmenaReceptaDTO;
import com.cuisinecruise.backend.dto.KreiranjeReceptaDTO;
import com.cuisinecruise.backend.dto.KreiranjeReceptaDTO.DodatniPodaci;
import com.cuisinecruise.backend.service.ReceptMediaStorage.Fajlovi;
import com.cuisinecruise.backend.dto.OcenaStatistikaDTO;
import com.cuisinecruise.backend.dto.ReceptDetaljiDTO;
import com.cuisinecruise.backend.dto.ReceptPretragaDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.model.Recept;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.OcenaReceptaRepository;
import com.cuisinecruise.backend.repository.ReceptRepository;
import com.cuisinecruise.backend.repository.TipJelaRepository;
import com.cuisinecruise.backend.repository.TipObrokaRepository;
import com.cuisinecruise.backend.repository.TipIshraneRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReceptService {

    private final ReceptRepository receptRepository;
    private final KorisnikRepository korisnikRepository;
    private final OcenaReceptaRepository ocenaRepository;
    private final TipJelaRepository tipJelaRepository;
    private final TipObrokaRepository tipObrokaRepository;
    private final TipIshraneRepository tipIshraneRepository;
    private final SastojakReceptaService sastojakService;
    private final ReceptMediaStorage mediji;

    public ReceptService(
            ReceptRepository receptRepository,
            KorisnikRepository korisnikRepository,
            OcenaReceptaRepository ocenaRepository,
            TipJelaRepository tipJelaRepository,
            TipObrokaRepository tipObrokaRepository,
            TipIshraneRepository tipIshraneRepository,
            SastojakReceptaService sastojakService,
            ReceptMediaStorage mediji) {

        this.receptRepository = receptRepository;
        this.korisnikRepository = korisnikRepository;
        this.ocenaRepository = ocenaRepository;
        this.tipJelaRepository = tipJelaRepository;
        this.tipObrokaRepository = tipObrokaRepository;
        this.tipIshraneRepository = tipIshraneRepository;
        this.sastojakService = sastojakService;
        this.mediji = mediji;
    }

    public List<Recept> getAll() {
        return receptRepository.findByModerisanFalse();
    }

    public List<Recept> getByAuthorId(String autorId) {
        if (autorId == null || autorId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID autora je obavezan.");
        }
        return receptRepository.findByAutorIdAndModerisanFalse(autorId.trim());
    }

    @Transactional(readOnly = true)
    public Optional<ReceptDetaljiDTO> getById(Long id) {
        return receptRepository.findByIdAndModerisanFalse(id).map(sastojakService::detalji);
    }

    public Page<ReceptPretragaDTO> searchRecipes(
            String query,
            Pageable pageable) {

        Page<Recept> recepti;

        if (query == null || query.isBlank()) {
            recepti = receptRepository.findByModerisanFalse(pageable);
        } else {
            recepti = receptRepository
                    .findByNazivContainingIgnoreCaseAndModerisanFalse(
                            query.trim(),
                            pageable
                    );
        }

        Set<String> autorIds = recepti.getContent()
                .stream()
                .map(Recept::getAutorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, String> autori = korisnikRepository
                .findAllById(autorIds)
                .stream()
                .collect(Collectors.toMap(
                        Korisnik::getId,
                        Korisnik::getKorisnickoIme
                ));

        Set<Long> receptIds = recepti.getContent()
                .stream()
                .map(Recept::getId)
                .collect(Collectors.toSet());

        Map<Long, OcenaStatistikaDTO> statistike =
                receptIds.isEmpty()
                        ? Map.of()
                        : ocenaRepository.findStatistike(receptIds)
                        .stream()
                        .collect(Collectors.toMap(
                                OcenaStatistikaDTO::receptId,
                                s -> s
                        ));

        return recepti.map(recept -> new ReceptPretragaDTO(
                recept.getId(),
                recept.getNaziv(),
                recept.getBrojPorcija(),
                recept.getTrajanjePripremeMinuti(),
                recept.getRegionAutora(),
                recept.getImageUrl(),
                autori.getOrDefault(
                        recept.getAutorId(),
                        "Unknown author"
                ),
                statistike.containsKey(recept.getId())
                        ? Math.round(
                        statistike.get(recept.getId())
                                .prosecnaOcena() * 100.0
                ) / 100.0
                        : 0,
                statistike.containsKey(recept.getId())
                        ? statistike.get(recept.getId())
                        .brojOcena()
                        : 0
        ));
    }

    @Transactional
    public ReceptDetaljiDTO kreirajRecept(
            KreiranjeReceptaDTO zahtev,
            Fajlovi fajlovi,
            Principal principal) {

        Korisnik autor = pronadjiPrijavljenogKorisnika(principal);

        if (zahtev == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Podaci recepta su obavezni."
            );
        }

        Recept recept = new Recept();

        popuniPodatke(
                recept,
                zahtev.naziv(),
                zahtev.opis(),
                zahtev.brojPorcija(),
                zahtev.trajanjePripremeMinuti(),
                zahtev.regionAutora()
        );

        postaviTipove(recept, zahtev.tipJelaId(), zahtev.tipObrokaId(), zahtev.tipIshraneId());

        recept.setAutorId(autor.getId());
        postaviDodatke(recept, zahtev.dodaci(), fajlovi);

        receptRepository.save(recept);
        sastojakService.sacuvaj(recept, zahtev.sastojci());
        return sastojakService.detalji(recept);
    }

    @Transactional
    public ReceptDetaljiDTO izmeniRecept(
            Long id,
            IzmenaReceptaDTO zahtev,
            Fajlovi fajlovi,
            Principal principal) {

        Korisnik korisnik = pronadjiPrijavljenogKorisnika(principal);

        Recept recept = pronadjiRecept(id);

        proveriAutora(recept, korisnik);

        if (zahtev == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Podaci za izmenu su obavezni."
            );
        }

        // Izmena sastojaka iz detalja recepta ne šalje tipove.
        boolean samoSastojci = zahtev.tipJelaId() == null
                && zahtev.tipObrokaId() == null
                && zahtev.tipIshraneId() == null
                && Objects.equals(zahtev.naziv(), recept.getNaziv())
                && Objects.equals(zahtev.opis(), recept.getOpis())
                && Objects.equals(zahtev.brojPorcija(), recept.getBrojPorcija())
                && Objects.equals(zahtev.trajanjePripremeMinuti(), recept.getTrajanjePripremeMinuti())
                && Objects.equals(zahtev.regionAutora(), recept.getRegionAutora());

        popuniPodatke(
                recept,
                zahtev.naziv(),
                zahtev.opis(),
                zahtev.brojPorcija(),
                zahtev.trajanjePripremeMinuti(),
                zahtev.regionAutora()
        );

        if (!samoSastojci) {
            postaviTipove(recept, zahtev.tipJelaId(), zahtev.tipObrokaId(), zahtev.tipIshraneId());
        }

        postaviDodatke(recept, zahtev.dodaci(), fajlovi);
        sastojakService.sacuvaj(recept, zahtev.sastojci());
        return sastojakService.detalji(recept);
    }

    @Transactional
    public void obrisiRecept(
            Long id,
            Principal principal) {

        Korisnik korisnik = pronadjiPrijavljenogKorisnika(principal);

        Recept recept = pronadjiRecept(id);

        proveriAutora(recept, korisnik);

        mediji.ukloniPosleUpisa(recept.getImageUrl());
        mediji.ukloniPosleUpisa(recept.getVideoUrl());
        recept.getFotografije().forEach(mediji::ukloniPosleUpisa);
        receptRepository.delete(recept);
    }

    private void postaviDodatke(Recept recept, DodatniPodaci podaci, Fajlovi fajlovi) {
        // Raniji JSON zahtevi, uključujući izmenu samo sastojaka, ne šalju dodatke.
        if (podaci == null && fajlovi.prazni()) return;
        if (podaci == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nedostaju podaci o medijima.");
        }

        String drzava = tekst(podaci.drzava(), 255);
        String region = tekst(podaci.regionPorekla(), 255);
        String grad = tekst(podaci.grad(), 255);
        Double sirina = podaci.sirina();
        Double duzina = podaci.duzina();
        boolean imaPoreklo = drzava != null || region != null || grad != null;
        if (imaPoreklo || sirina != null || duzina != null) {
            if (!imaPoreklo || sirina == null || duzina == null
                    || !Double.isFinite(sirina) || Math.abs(sirina) > 90
                    || !Double.isFinite(duzina) || Math.abs(duzina) > 180) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Za poreklo unesite državu, region ili grad i obe ispravne koordinate.");
            }
        }
        recept.setDrzava(drzava);
        recept.setRegionPorekla(region);
        recept.setGrad(grad);
        recept.setSirina(sirina);
        recept.setDuzina(duzina);
        recept.setPrica(tekst(podaci.prica(), 10000));

        String link = tekst(podaci.videoLink(), 2048);
        if (link != null) {
            try {
                URI uri = URI.create(link);
                if (uri.getHost() == null || uri.getUserInfo() != null
                        || !("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
                    throw new IllegalArgumentException();
                }
            } catch (IllegalArgumentException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Neispravan link ka videu.");
            }
        }
        mediji.azuriraj(recept, podaci, fajlovi, link);
    }

    private String tekst(String vrednost, int maksimum) {
        if (vrednost == null || vrednost.isBlank()) return null;
        String tekst = vrednost.trim();
        if (tekst.length() > maksimum) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Prekoračena dužina teksta. Dozvoljeno je do " + maksimum + " znakova.");
        }
        return tekst;
    }

    private void postaviTipove(Recept recept, Long tipJelaId, Long tipObrokaId, Long tipIshraneId) {

        if (tipJelaId == null || !tipJelaRepository.existsById(tipJelaId)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Izaberite postojeci tip jela."
            );
        }

        if (tipObrokaId == null || !tipObrokaRepository.existsById(tipObrokaId)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Izaberite postojeci tip obroka."
            );
        }

        if (tipIshraneId == null || !tipIshraneRepository.existsById(tipIshraneId)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Izaberite postojeci tip ishrane."
            );
        }

        recept.setTipJelaId(tipJelaId);
        recept.setTipObrokaId(tipObrokaId);
        recept.setTipIshraneId(tipIshraneId);
    }

    private Korisnik pronadjiPrijavljenogKorisnika(
            Principal principal) {

        if (principal == null
                || principal.getName() == null
                || "anonymousUser".equals(principal.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Potrebna je prijava."
            );
        }

        return korisnikRepository
                .findByKorisnickoIme(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Prijavljeni korisnik nije pronadjen."
                ));
    }

    private Recept pronadjiRecept(Long id) {

        return receptRepository
                .findByIdAndModerisanFalse(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recept nije pronadjen."
                ));
    }

    private void proveriAutora(
            Recept recept,
            Korisnik korisnik) {

        if (!Objects.equals(
                recept.getAutorId(),
                korisnik.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Samo autor moze da menja ili brise recept."
            );
        }
    }

    private void popuniPodatke(
            Recept recept,
            String naziv,
            String opis,
            Integer brojPorcija,
            Integer trajanjePripremeMinuti,
            String regionAutora) {

        if (naziv == null || naziv.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Naziv recepta je obavezan."
            );
        }

        String cistNaziv = naziv.trim();

        if (cistNaziv.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Naziv ne sme imati vise od 255 znakova."
            );
        }

        if (brojPorcija == null || brojPorcija <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Broj porcija mora biti veci od nule."
            );
        }

        if (trajanjePripremeMinuti == null
                || trajanjePripremeMinuti < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Trajanje pripreme ne sme biti negativno."
            );
        }

        String cistRegion = null;

        if (regionAutora != null && !regionAutora.isBlank()) {
            cistRegion = regionAutora.trim();

            if (cistRegion.length() > 255) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Region ne sme imati vise od 255 znakova."
                );
            }
        }

        String cistOpis = null;

        if (opis != null && !opis.isBlank()) {
            cistOpis = opis.trim();
        }

        recept.setNaziv(cistNaziv);
        recept.setOpis(cistOpis);
        recept.setBrojPorcija(brojPorcija);
        recept.setTrajanjePripremeMinuti(trajanjePripremeMinuti);
        recept.setRegionAutora(cistRegion);
    }
}
