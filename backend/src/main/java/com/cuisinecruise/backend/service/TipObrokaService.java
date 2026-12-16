package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.TipObrokaDTO;
import com.cuisinecruise.backend.dto.IzmenaTipaObrokaDTO;
import com.cuisinecruise.backend.model.TipObroka;
import com.cuisinecruise.backend.repository.TipObrokaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TipObrokaService {

    @Autowired
    private TipObrokaRepository tipObrokaRepository;

    public List<TipObrokaDTO> getAll() {
        return tipObrokaRepository.findAll(Sort.by("id"))
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Optional<TipObrokaDTO> getById(long id) {
        return tipObrokaRepository.findById(id)
                .map(this::toDTO);
    }

    @Transactional
    public TipObrokaDTO dodajTipObroka(
            IzmenaTipaObrokaDTO zahtev) {

        String naziv = proveriNaziv(zahtev);
        TipObroka tipObroka = new TipObroka(naziv);

        return toDTO(tipObrokaRepository.save(tipObroka));
    }

    @Transactional
    public Optional<TipObrokaDTO> izmeniTipObroka(
            long id, IzmenaTipaObrokaDTO zahtev) {

        Optional<TipObroka> rezultat =
                tipObrokaRepository.findById(id);

        if (rezultat.isEmpty()) {
            return Optional.empty();
        }

        TipObroka tipObroka = rezultat.get();
        tipObroka.setNaziv(proveriNaziv(zahtev));

        return Optional.of(
                toDTO(tipObrokaRepository.save(tipObroka))
        );
    }

    @Transactional
    public boolean obrisiTipObroka(long id) {

        Optional<TipObroka> rezultat =
                tipObrokaRepository.findById(id);

        if (rezultat.isEmpty()) {
            return false;
        }

        tipObrokaRepository.delete(rezultat.get());
        return true;
    }

    private String proveriNaziv(IzmenaTipaObrokaDTO zahtev) {

        if (zahtev == null || zahtev.name() == null
                || zahtev.name().isBlank()) {

            throw new IllegalArgumentException(
                    "Naziv tipa obroka je obavezan."
            );
        }

        String naziv = zahtev.name().strip();

        if (naziv.codePointCount(0, naziv.length()) > 100) {
            throw new IllegalArgumentException(
                    "Naziv tipa obroka ne sme imati više od 100 znakova."
            );
        }

        return naziv;
    }

    private TipObrokaDTO toDTO(TipObroka tipObroka) {
        return new TipObrokaDTO(
                tipObroka.getId(),
                tipObroka.getNaziv()
        );
    }
}