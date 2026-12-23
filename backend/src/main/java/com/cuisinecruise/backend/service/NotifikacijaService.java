package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.NotifikacijaDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.model.Notifikacija;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.NotifikacijaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NotifikacijaService {

    @Autowired
    private NotifikacijaRepository notifikacijaRepository;

    @Autowired
    private KorisnikRepository korisnikRepository;

    @Transactional(readOnly = true)
    public List<NotifikacijaDTO> getPrimljene(String korisnickoIme) {

        Korisnik korisnik = pronadjiKorisnika(korisnickoIme);

        return notifikacijaRepository
                .findByPrimalacIdOrderByDatumDescIdDesc(korisnik.getId())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotifikacijaDTO> getPoslate(String korisnickoIme) {

        Korisnik korisnik = pronadjiKorisnika(korisnickoIme);

        return notifikacijaRepository
                .findByPosiljalacIdOrderByDatumDescIdDesc(korisnik.getId())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getBrojNeprocitanih(String korisnickoIme) {

        Korisnik korisnik = pronadjiKorisnika(korisnickoIme);

        return notifikacijaRepository
                .countByPrimalacIdAndProcitanaFalse(korisnik.getId());
    }

    @Transactional
    public NotifikacijaDTO oznaciKaoProcitanu(
            Long id, String korisnickoIme) {

        Korisnik korisnik = pronadjiKorisnika(korisnickoIme);

        Notifikacija notifikacija = notifikacijaRepository
                .findByIdAndPrimalacId(id, korisnik.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notifikacija nije pronađena."
                ));

        notifikacija.setProcitana(true);

        return toDTO(notifikacijaRepository.save(notifikacija));
    }

    @Transactional
    public NotifikacijaDTO kreirajNotifikaciju(
            String posiljalac,
            String primalac,
            String naslov,
            String poruka) {

        Korisnik korisnikPosiljalac = pronadjiKorisnika(posiljalac);
        Korisnik korisnikPrimalac = pronadjiKorisnika(primalac);

        Notifikacija notifikacija = new Notifikacija(
                korisnikPosiljalac.getId(),
                korisnikPrimalac.getId(),
                naslov,
                poruka
        );

        return toDTO(notifikacijaRepository.save(notifikacija));
    }

    private Korisnik pronadjiKorisnika(String korisnickoIme) {

        return korisnikRepository
                .findByKorisnickoIme(korisnickoIme)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Korisnik nije pronađen."
                ));
    }

    private NotifikacijaDTO toDTO(Notifikacija notifikacija) {

        return new NotifikacijaDTO(
                notifikacija.getId(),
                notifikacija.getPosiljalacId(),
                notifikacija.getPrimalacId(),
                notifikacija.getNaslov(),
                notifikacija.getPoruka(),
                notifikacija.getDatum(),
                notifikacija.getProcitana()
        );
    }
}