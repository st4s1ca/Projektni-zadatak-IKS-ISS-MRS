package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.PredlogKategorijeDTO;
import com.cuisinecruise.backend.model.KategorijaNamirnice;
import com.cuisinecruise.backend.model.PredlogKategorije;
import com.cuisinecruise.backend.model.PredlogKategorije.StatusPredloga;
import com.cuisinecruise.backend.repository.KategorijaNamirniceRepository;
import com.cuisinecruise.backend.repository.PredlogKategorijeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PredlogKategorijeService {

    @Autowired
    private PredlogKategorijeRepository predlogRepository;

    @Autowired
    private KategorijaNamirniceRepository kategorijaRepository;

    public List<PredlogKategorijeDTO> getAll() {
        return predlogRepository.findAll(Sort.by("predlogId"))
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public PredlogKategorijeDTO prihvatiPredlog(long id) {

        PredlogKategorije predlog = pronadjiNoviPredlog(id);

        String naziv = proveriNaziv(predlog.getPredlozeniNaziv());

        KategorijaNamirnice kategorija = kategorijaRepository
                .findAll()
                .stream()
                .filter(k -> k.getNazivKategorije()
                        .strip().equalsIgnoreCase(naziv))
                .findFirst()
                .orElseGet(() -> kategorijaRepository.saveAndFlush(
                        new KategorijaNamirnice(naziv)
                ));

        predlog.setStatus(StatusPredloga.PRIHVACEN);
        predlog.setReseniNaziv(kategorija.getNazivKategorije());

        return toDTO(predlogRepository.save(predlog));
    }

    @Transactional
    public PredlogKategorijeDTO odbijPredlog(long id) {

        PredlogKategorije predlog = pronadjiNoviPredlog(id);

        predlog.setStatus(StatusPredloga.ODBIJEN);
        predlog.setReseniNaziv(null);

        return toDTO(predlogRepository.save(predlog));
    }

    @Transactional
    public PredlogKategorijeDTO predloziAlternativu(
            long id, long kategorijaId) {

        PredlogKategorije predlog = pronadjiNoviPredlog(id);

        KategorijaNamirnice kategorija = kategorijaRepository
                .findById(kategorijaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Izabrana kategorija ne postoji."
                ));

        predlog.setStatus(StatusPredloga.REGULISAN);
        predlog.setReseniNaziv(kategorija.getNazivKategorije());

        return toDTO(predlogRepository.save(predlog));
    }

    private PredlogKategorije pronadjiNoviPredlog(long id) {

        PredlogKategorije predlog = predlogRepository
                .findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Predlog kategorije nije pronađen."
                ));

        if (predlog.getStatus() != StatusPredloga.NOV) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ovaj predlog je već obrađen."
            );
        }

        return predlog;
    }

    private String proveriNaziv(String naziv) {

        if (naziv == null || naziv.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Naziv kategorije je obavezan."
            );
        }

        naziv = naziv.strip();

        if (naziv.codePointCount(0, naziv.length()) > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Naziv kategorije ne sme imati više od 100 znakova."
            );
        }

        return naziv;
    }

    private PredlogKategorijeDTO toDTO(PredlogKategorije predlog) {

        return new PredlogKategorijeDTO(
                predlog.getPredlogId().toString(),
                predlog.getElement(),
                predlog.getPredlozeniNaziv(),
                predlog.getObrazlozenje(),
                predlog.getStatus(),
                predlog.getPodnosilac(),
                predlog.getDatum(),
                predlog.getReseniNaziv()
        );
    }
}