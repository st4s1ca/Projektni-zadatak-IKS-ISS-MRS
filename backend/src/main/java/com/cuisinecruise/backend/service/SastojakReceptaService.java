package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.ReceptDetaljiDTO;
import com.cuisinecruise.backend.dto.SastojakReceptaDTO;
import com.cuisinecruise.backend.dto.SastojakZahtevDTO;
import com.cuisinecruise.backend.model.Namirnica;
import com.cuisinecruise.backend.model.Recept;
import com.cuisinecruise.backend.model.SastojakRecepta;
import com.cuisinecruise.backend.repository.NamirnicaRepository;
import com.cuisinecruise.backend.repository.SastojakReceptaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SastojakReceptaService {

    private static final BigDecimal MAX_KOLICINA = new BigDecimal("99999999.99");

    private final NamirnicaRepository namirnicaRepository;
    private final SastojakReceptaRepository sastojakRepository;

    public SastojakReceptaService(NamirnicaRepository namirnicaRepository,
                                  SastojakReceptaRepository sastojakRepository) {
        this.namirnicaRepository = namirnicaRepository;
        this.sastojakRepository = sastojakRepository;
    }

    // Poziva se u istoj transakciji u kojoj se čuva recept.
    public void sacuvaj(Recept recept, List<SastojakZahtevDTO> zahtevi) {
        if (zahtevi == null) {
            return;
        }

        Set<Long> ids = new HashSet<>();
        for (SastojakZahtevDTO zahtev : zahtevi) {
            if (zahtev == null || zahtev.namirnicaId() == null) {
                throw greska("Za svaki sastojak izaberite namirnicu.");
            }
            if (!ids.add(zahtev.namirnicaId())) {
                throw greska("Ista namirnica može se dodati samo jednom.");
            }
        }

        Map<Long, Namirnica> namirnice = namirnicaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Namirnica::getId, Function.identity()));
        if (namirnice.size() != ids.size()) {
            throw greska("Izabrana namirnica ne postoji.");
        }

        Map<Long, SastojakRecepta> postojeci = sastojakRepository.findByReceptId(recept.getId())
                .stream()
                .collect(Collectors.toMap(s -> s.getNamirnica().getId(), Function.identity()));

        for (SastojakZahtevDTO zahtev : zahtevi) {
            Namirnica namirnica = namirnice.get(zahtev.namirnicaId());
            proveriMeru(namirnica, zahtev);

            SastojakRecepta sastojak = postojeci.remove(namirnica.getId());
            if (sastojak == null) {
                sastojakRepository.save(new SastojakRecepta(
                        recept, namirnica, zahtev.kolicina(), zahtev.jedinica()));
            } else {
                sastojak.izmeniMeru(zahtev.kolicina(), zahtev.jedinica());
            }
        }

        // Preostali sastojci nisu poslati u novoj listi.
        sastojakRepository.deleteAll(postojeci.values());
    }

    private void proveriMeru(Namirnica namirnica, SastojakZahtevDTO zahtev) {
        if (zahtev.jedinica() == null || !namirnica.getJedinicaMere()
                .dozvoljeneJedinice().contains(zahtev.jedinica())) {
            throw greska("Izaberite odgovarajuću jedinicu za namirnicu " + namirnica.getNaziv() + ".");
        }

        BigDecimal kolicina = zahtev.kolicina();
        if (kolicina == null) {
            if (!namirnica.isKolicinaOpciona()) {
                throw greska("Količina je obavezna za namirnicu " + namirnica.getNaziv() + ".");
            }
        } else if (kolicina.signum() <= 0 || kolicina.compareTo(MAX_KOLICINA) > 0
                || kolicina.stripTrailingZeros().scale() > 2) {
            throw greska("Količina za namirnicu " + namirnica.getNaziv()
                    + " mora biti od 0,01 do 99.999.999,99 sa najviše dve decimale.");
        }
    }

    private ResponseStatusException greska(String poruka) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, poruka);
    }

    public ReceptDetaljiDTO detalji(Recept recept) {
        List<SastojakRecepta> sastojci = sastojakRepository.findByReceptId(recept.getId());
        return new ReceptDetaljiDTO(
                recept.getId(), recept.getNaziv(), recept.getOpis(), recept.getBrojPorcija(),
                recept.getTrajanjePripremeMinuti(), recept.getRegionAutora(), recept.getAutorId(),
                recept.getImageUrl(), List.copyOf(recept.getFotografije()),
                recept.getVideoUrl(), recept.getVideoLink(), recept.getDrzava(),
                recept.getRegionPorekla(), recept.getGrad(), recept.getSirina(),
                recept.getDuzina(), recept.getPrica(),
                recept.getTipJelaId(), recept.getTipObrokaId(),
                recept.getTipIshraneId(),
                sastojci.stream().map(this::toDTO).toList(),
                NamirnicaService.alergeni(sastojci.stream()
                        .flatMap(s -> s.getNamirnica().getAlergeni().stream()))
        );
    }

    private SastojakReceptaDTO toDTO(SastojakRecepta sastojak) {
        Namirnica n = sastojak.getNamirnica();
        return new SastojakReceptaDTO(
                n.getId(), n.getNaziv(), n.getTip(), sastojak.getKolicina(),
                sastojak.getJedinica(), n.isKolicinaOpciona()
        );
    }
}
