package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.AdministratorskaPrijavaDTO;
import com.cuisinecruise.backend.dto.OdbijanjePrijaveDTO;
import com.cuisinecruise.backend.model.*;
import com.cuisinecruise.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ModeracijaPrijaveService {
    private final PrijavaSadrzajaRepository prijave;
    private final KorisnikRepository korisnici;
    private final ReceptRepository recepti;
    private final KomentarReceptaRepository komentari;
    private final FotografijaKomentaraRepository fotografije;
    private final ObavestenjePrijaveRepository obavestenja;
    private final KomentarFotoStorage fotoStorage;
    private final NotifikacijaRepository notifikacije;

    public ModeracijaPrijaveService(PrijavaSadrzajaRepository prijave,
                                   KorisnikRepository korisnici,
                                   ReceptRepository recepti,
                                   KomentarReceptaRepository komentari,
                                   FotografijaKomentaraRepository fotografije,
                                   ObavestenjePrijaveRepository obavestenja,
                                   KomentarFotoStorage fotoStorage, NotifikacijaRepository notifikacije) {
        this.prijave = prijave;
        this.korisnici = korisnici;
        this.recepti = recepti;
        this.komentari = komentari;
        this.fotografije = fotografije;
        this.obavestenja = obavestenja;
        this.fotoStorage = fotoStorage;
        this.notifikacije = notifikacije;
    }

    @Transactional(readOnly = true)
    public List<AdministratorskaPrijavaDTO> sve() {
        return prijave.findAllByOrderByDatumPodnosenjaDescIdDesc()
                .stream().map(this::toDTO).toList();
    }

    @Transactional
    public AdministratorskaPrijavaDTO prihvati(Long id) {

        PrijavaSadrzaja prijava = novaZakljucana(id);
        prijava.prihvati();
        notifikacije.save(Notifikacija.sistemska(prijava.getPodnosilacId(), "Report accepted", "Your report #" + id + " has been accepted."));
        obavestenja.save(new ObavestenjePrijave(prijava.getId(), prijava.getPodnosilacId(), StatusPrijave.PRIHVACENA, "Tvoja prijava #" + id + " je prihvaćena."));
        return toDTO(prijava);
    }


    @Transactional
    public AdministratorskaPrijavaDTO odbij(Long id, OdbijanjePrijaveDTO zahtev) {

        String razlog = zahtev == null || zahtev.razlog() == null ? "" : zahtev.razlog().strip();

        if (razlog.length() < 5 || razlog.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Razlog odbijanja mora imati 5-1000 karaktera.");
        }

        PrijavaSadrzaja prijava = novaZakljucana(id);
        prijava.odbij(razlog);
        notifikacije.save(Notifikacija.sistemska(prijava.getPodnosilacId(), "Report rejected", "Your report #" + id + " has been rejected. Reason: " + razlog));
        obavestenja.save(new ObavestenjePrijave(prijava.getId(), prijava.getPodnosilacId(), StatusPrijave.ODBIJENA, "Tvoja prijava #" + id + " je odbijena. Razlog: " + razlog));
        return toDTO(prijava);
    }


    @Transactional
    public AdministratorskaPrijavaDTO ukloni(Long id) {
        PrijavaSadrzaja prijava = prijave.findZakljucano(id)
                .orElseThrow(this::nijePronadjena);
        if (prijava.getStatus() != StatusPrijave.PRIHVACENA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Sadržaj se može ukloniti tek nakon prihvatanja prijave.");
        }
        if (prijava.isSadrzajUklonjen() || sadrzajUklonjen(prijava)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sadržaj je već uklonjen.");
        }
        Long target = prijava.getSadrzajId();
        switch (prijava.getTipSadrzaja()) {
            case RECEPT -> {
                Recept recept = recepti.findById(target).orElseThrow(this::nijePronadjena);
                recept.setModerisan(true); // Soft-delete: ne gubimo postojece komentare i ocene.
            }
            case KOMENTAR -> {
                KomentarRecepta komentar = komentari.findById(target).orElseThrow(this::nijePronadjena);
                List<FotografijaKomentara> slike = fotografije.findByKomentarId(target);
                fotografije.deleteAll(slike);
                slike.forEach(slika -> fotoStorage.ukloniPosleUspesnogUpisa(slika.getUrl()));
                komentar.obrisi(); // Ostavlja placeholder za hijerarhiju odgovora.
            }
            case FOTOGRAFIJA -> {
                FotografijaKomentara slika = fotografije.findById(target).orElseThrow(this::nijePronadjena);
                fotografije.delete(slika);
                fotoStorage.ukloniPosleUspesnogUpisa(slika.getUrl());
            }
        }
        prijava.oznaciUklonjen();
        return toDTO(prijava);
    }

    private PrijavaSadrzaja novaZakljucana(Long id) {
        PrijavaSadrzaja prijava = prijave.findZakljucano(id).orElseThrow(this::nijePronadjena);
        if (prijava.getStatus() != StatusPrijave.NOVA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Moguće je obraditi samo prijavu sa statusom NOVA.");
        }
        return prijava;
    }

    private AdministratorskaPrijavaDTO toDTO(PrijavaSadrzaja prijava) {
        String podnosilac = korisnici.findById(prijava.getPodnosilacId())
                .map(Korisnik::getKorisnickoIme).orElse("Nepoznat korisnik");
        Long target = prijava.getSadrzajId();
        String naslov;
        String pregled = null;
        String url = null;
        Long receptId = null;
        boolean removed = sadrzajUklonjen(prijava);

        switch (prijava.getTipSadrzaja()) {
            case RECEPT -> {
                naslov = "Recept #" + target;
                var recept = recepti.findById(target);
                if (recept.isPresent()) {
                    naslov = recept.get().getNaziv();
                    pregled = recept.get().getOpis();
                    url = recept.get().getImageUrl();
                    receptId = target;
                }
            }
            case KOMENTAR -> {
                naslov = "Komentar #" + target;
                var komentar = komentari.findById(target);
                if (komentar.isPresent()) {
                    pregled = komentar.get().isObrisan() ? null : komentar.get().getTekst();
                    receptId = komentar.get().getReceptId();
                }
            }
            case FOTOGRAFIJA -> {
                naslov = "Fotografija #" + target;
                var foto = fotografije.findById(target);
                if (foto.isPresent()) {
                    url = foto.get().getUrl();
                    var komentar = komentari.findById(foto.get().getKomentarId());
                    receptId = komentar.map(KomentarRecepta::getReceptId).orElse(null);
                }
            }
            default -> throw new IllegalStateException("Nepodrzan tip prijave");
        }
        return new AdministratorskaPrijavaDTO(prijava.getId(), prijava.getTipSadrzaja(),
                target, prijava.getRazlog(), podnosilac, prijava.getDatumPodnosenja(),
                prijava.getStatus(), prijava.getRazlogOdbijanja(), prijava.getDatumObrade(),
                removed, naslov, pregled, removed ? null : url, receptId);
    }

    private boolean sadrzajUklonjen(PrijavaSadrzaja p) {
        if (p.isSadrzajUklonjen()) return true;
        return switch (p.getTipSadrzaja()) {
            case RECEPT -> recepti.findById(p.getSadrzajId())
                    .map(Recept::isModerisan).orElse(true);
            case KOMENTAR -> komentari.findById(p.getSadrzajId())
                    .map(KomentarRecepta::isObrisan).orElse(true);
            case FOTOGRAFIJA -> !fotografije.existsById(p.getSadrzajId());
        };
    }

    private ResponseStatusException nijePronadjena() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Prijava ili sadržaj nije pronađen.");
    }
}
