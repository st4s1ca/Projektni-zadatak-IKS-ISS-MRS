package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.TipIshraneDTO;
import com.cuisinecruise.backend.dto.IzmenaTipaIshraneDTO;
import com.cuisinecruise.backend.model.TipIshrane;
import com.cuisinecruise.backend.repository.TipIshraneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TipIshraneService {

    @Autowired
    private TipIshraneRepository tipIshraneRepository;

    public List<TipIshraneDTO> getAll() {
        return tipIshraneRepository.findAll(Sort.by("id"))
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Optional<TipIshraneDTO> getById(long id) {
        return tipIshraneRepository.findById(id)
                .map(this::toDTO);
    }

    @Transactional
    public TipIshraneDTO dodajTipIshrane(
            IzmenaTipaIshraneDTO zahtev) {

        String naziv = proveriNaziv(zahtev);
        TipIshrane tipIshrane = new TipIshrane(naziv);

        return toDTO(tipIshraneRepository.save(tipIshrane));
    }

    @Transactional
    public Optional<TipIshraneDTO> izmeniTipIshrane(
            long id, IzmenaTipaIshraneDTO zahtev) {

        Optional<TipIshrane> rezultat =
                tipIshraneRepository.findById(id);

        if (rezultat.isEmpty()) {
            return Optional.empty();
        }

        TipIshrane tipIshrane = rezultat.get();
        tipIshrane.setNaziv(proveriNaziv(zahtev));

        return Optional.of(
                toDTO(tipIshraneRepository.save(tipIshrane))
        );
    }

    @Transactional
    public boolean obrisiTipIshrane(long id) {

        Optional<TipIshrane> rezultat =
                tipIshraneRepository.findById(id);

        if (rezultat.isEmpty()) {
            return false;
        }

        tipIshraneRepository.delete(rezultat.get());
        return true;
    }

    private String proveriNaziv(IzmenaTipaIshraneDTO zahtev) {

        if (zahtev == null || zahtev.name() == null
                || zahtev.name().isBlank()) {

            throw new IllegalArgumentException(
                    "Naziv tipa ishrane je obavezan."
            );
        }

        String naziv = zahtev.name().strip();

        if (naziv.codePointCount(0, naziv.length()) > 100) {
            throw new IllegalArgumentException(
                    "Naziv tipa ishrane ne sme imati više od 100 znakova."
            );
        }

        return naziv;
    }

    private TipIshraneDTO toDTO(TipIshrane tipIshrane) {
        return new TipIshraneDTO(
                tipIshrane.getId(),
                tipIshrane.getNaziv()
        );
    }
}