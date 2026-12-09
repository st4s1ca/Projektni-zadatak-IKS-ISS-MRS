package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.IzmenaKategorijeNamirniceDTO;
import com.cuisinecruise.backend.dto.KategorijaNamirniceDTO;
import com.cuisinecruise.backend.model.KategorijaNamirnice;
import com.cuisinecruise.backend.repository.KategorijaNamirniceRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class KategorijaNamirniceService {

    @Autowired
    private KategorijaNamirniceRepository kategorijaRepository;

    public List<KategorijaNamirniceDTO> getAll() {
        return kategorijaRepository.findAll(Sort.by("kategorijaId"))
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Optional<KategorijaNamirniceDTO> getById(long id) {
        return kategorijaRepository.findById(id)
                .map(this::toDTO);
    }

    @Transactional
    public KategorijaNamirniceDTO dodajKategoriju(
            IzmenaKategorijeNamirniceDTO zahtev) {
        String naziv = proveriNaziv(zahtev);
        KategorijaNamirnice kategorija = new KategorijaNamirnice(0, naziv);

        return toDTO(kategorijaRepository.save(kategorija));
    }

    @Transactional
    public Optional<KategorijaNamirniceDTO> izmeniKategoriju(
            long id, IzmenaKategorijeNamirniceDTO zahtev) {
        Optional<KategorijaNamirnice> rezultat =
                kategorijaRepository.findById(id);

        if (rezultat.isEmpty()) {
            return Optional.empty();
        }

        KategorijaNamirnice kategorija = rezultat.get();
        kategorija.setNazivKategorije(proveriNaziv(zahtev));

        return Optional.of(toDTO(kategorijaRepository.save(kategorija)));
    }

    @Transactional
    public boolean obrisiKategoriju(long id) {
        Optional<KategorijaNamirnice> rezultat =
                kategorijaRepository.findById(id);

        if (rezultat.isEmpty()) {
            return false;
        }

        kategorijaRepository.delete(rezultat.get());
        return true;
    }

    private String proveriNaziv(IzmenaKategorijeNamirniceDTO zahtev) {
        if (zahtev == null || zahtev.name() == null || zahtev.name().isBlank()) {
            throw new IllegalArgumentException("Naziv kategorije je obavezan.");
        }

        String naziv = zahtev.name().strip();

        if (naziv.codePointCount(0, naziv.length()) > 100) {
            throw new IllegalArgumentException(
                    "Naziv kategorije ne sme imati više od 100 znakova."
            );
        }

        return naziv;
    }

    private KategorijaNamirniceDTO toDTO(KategorijaNamirnice kategorija) {
        return new KategorijaNamirniceDTO(
                kategorija.getKategorijaId(),
                kategorija.getNazivKategorije()
        );
    }
}