package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.TipJelaDTO;
import com.cuisinecruise.backend.dto.IzmenaTipaJelaDTO;
import com.cuisinecruise.backend.model.TipJela;
import com.cuisinecruise.backend.repository.TipJelaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TipJelaService {

    @Autowired
    private TipJelaRepository tipJelaRepository;

    public List<TipJelaDTO> getAll() {
        return tipJelaRepository.findAll(Sort.by("id"))
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Optional<TipJelaDTO> getById(long id) {
        return tipJelaRepository.findById(id)
                .map(this::toDTO);
    }

    @Transactional
    public TipJelaDTO dodajTipJela(
            IzmenaTipaJelaDTO zahtev) {

        String naziv = proveriNaziv(zahtev);
        TipJela tipJela = new TipJela(naziv);

        return toDTO(tipJelaRepository.save(tipJela));
    }

    @Transactional
    public Optional<TipJelaDTO> izmeniTipJela(
            long id, IzmenaTipaJelaDTO zahtev) {

        Optional<TipJela> rezultat =
                tipJelaRepository.findById(id);

        if (rezultat.isEmpty()) {
            return Optional.empty();
        }

        TipJela tipJela = rezultat.get();
        tipJela.setNaziv(proveriNaziv(zahtev));

        return Optional.of(
                toDTO(tipJelaRepository.save(tipJela))
        );
    }

    @Transactional
    public boolean obrisiTipJela(long id) {

        Optional<TipJela> rezultat =
                tipJelaRepository.findById(id);

        if (rezultat.isEmpty()) {
            return false;
        }

        tipJelaRepository.delete(rezultat.get());
        return true;
    }

    private String proveriNaziv(IzmenaTipaJelaDTO zahtev) {

        if (zahtev == null || zahtev.name() == null
                || zahtev.name().isBlank()) {

            throw new IllegalArgumentException(
                    "Naziv tipa jela je obavezan."
            );
        }

        String naziv = zahtev.name().strip();

        if (naziv.codePointCount(0, naziv.length()) > 100) {
            throw new IllegalArgumentException(
                    "Naziv tipa jela ne sme imati više od 100 znakova."
            );
        }

        return naziv;
    }

    private TipJelaDTO toDTO(TipJela tipJela) {
        return new TipJelaDTO(
                tipJela.getId(),
                tipJela.getNaziv()
        );
    }
}