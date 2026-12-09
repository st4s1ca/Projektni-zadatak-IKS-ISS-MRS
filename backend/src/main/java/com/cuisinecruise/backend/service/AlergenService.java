package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.AlergenDTO;
import com.cuisinecruise.backend.dto.IzmenaAlergenaDTO;
import com.cuisinecruise.backend.model.Alergen;
import com.cuisinecruise.backend.repository.AlergenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AlergenService {

    @Autowired
    private AlergenRepository alergenRepository;

    public List<AlergenDTO> getAll() {
        return alergenRepository.findAll(Sort.by("alergenId"))
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Optional<AlergenDTO> getById(long id) {
        return alergenRepository.findById(id)
                .map(this::toDTO);
    }

    @Transactional
    public AlergenDTO dodajAlergen(
            IzmenaAlergenaDTO zahtev) {
        String naziv = proveriNaziv(zahtev);
        Alergen alergen = new Alergen(naziv);

        return toDTO(alergenRepository.save(alergen));
    }

    @Transactional
    public Optional<AlergenDTO> izmeniAlergen(
            long id, IzmenaAlergenaDTO zahtev) {
        Optional<Alergen> rezultat =
                alergenRepository.findById(id);

        if (rezultat.isEmpty()) {
            return Optional.empty();
        }

        Alergen alergen = rezultat.get();
        alergen.setNazivAlergena(proveriNaziv(zahtev));

        return Optional.of(toDTO(alergenRepository.save(alergen)));
    }

    @Transactional
    public boolean obrisiAlergen(long id) {
        Optional<Alergen> rezultat =
                alergenRepository.findById(id);

        if (rezultat.isEmpty()) {
            return false;
        }

        alergenRepository.delete(rezultat.get());
        return true;
    }

    private String proveriNaziv(IzmenaAlergenaDTO zahtev) {
        if (zahtev == null || zahtev.name() == null || zahtev.name().isBlank()) {
            throw new IllegalArgumentException("Naziv alergena je obavezan.");
        }

        String naziv = zahtev.name().strip();

        if (naziv.codePointCount(0, naziv.length()) > 100) {
            throw new IllegalArgumentException(
                    "Naziv alergena ne sme imati više od 100 znakova."
            );
        }

        return naziv;
    }

    private AlergenDTO toDTO(Alergen alergen) {
        return new AlergenDTO(
                alergen.getAlergenId(),
                alergen.getNazivAlergena()
        );
    }
}
