package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.PredlogKategorijeDTO;
import com.cuisinecruise.backend.model.KategorijaNamirnice;
import com.cuisinecruise.backend.model.Namirnica;
import com.cuisinecruise.backend.model.PredlogKategorije;
import com.cuisinecruise.backend.model.PredlogKategorije.StatusPredloga;
import com.cuisinecruise.backend.repository.KategorijaNamirniceRepository;
import com.cuisinecruise.backend.repository.NamirnicaRepository;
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

    @Autowired
    private NotifikacijaService notifikacijaService;

    @Autowired
    private NamirnicaRepository ingredientRepository;

    public List<PredlogKategorijeDTO> getAll() {
        return predlogRepository.findAll(Sort.by("predlogId"))
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public PredlogKategorijeDTO submitSuggestion(Long ingredientId, String proposedName, String explanation, String username) {

        String name = proveriNaziv(proposedName);

        Namirnica ingredient = findIngredient(ingredientId);

        if (kategorijaRepository.countMatchingNames(name) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this name already exists.");
        }

        String details = explanation == null || explanation.isBlank() ? null : explanation.strip();

        PredlogKategorije suggestion = new PredlogKategorije(ingredient.getNaziv(), name, details, username);

        suggestion.setNamirnicaId(ingredient.getId());

        suggestion = predlogRepository.saveAndFlush(suggestion);

        String message = username + " suggested the category “" + name + "” for " + ingredient.getNaziv() + ".";

        notifikacijaService.kreirajNotifikaciju(username, "admin", "New ingredient category suggestion", message);

        return toDTO(suggestion);
    }

    @Transactional
    public PredlogKategorijeDTO prihvatiPredlog(long id, String administrator) {

        PredlogKategorije predlog = pronadjiNoviPredlog(id);

        String naziv = proveriNaziv(predlog.getPredlozeniNaziv());

        KategorijaNamirnice kategorija = kategorijaRepository.findAll()
                .stream()
                .filter(k -> k.getNazivKategorije().strip().equalsIgnoreCase(naziv))
                .findFirst()
                .orElseGet(() -> kategorijaRepository.saveAndFlush(new KategorijaNamirnice(naziv)));

        if (predlog.getNamirnicaId() != null) {
            Namirnica ingredient = findIngredient(predlog.getNamirnicaId());
            ingredient.setKategorija(kategorija);
        }

        predlog.setStatus(StatusPredloga.PRIHVACEN);
        predlog.setReseniNaziv(kategorija.getNazivKategorije());

        String message = "Your suggestion for the category “" + predlog.getPredlozeniNaziv() + "” has been accepted.";

        notifikacijaService.kreirajNotifikaciju(administrator, predlog.getPodnosilac(), "Category suggestion accepted", message);

        return toDTO(predlogRepository.save(predlog));
    }

    @Transactional
    public PredlogKategorijeDTO odbijPredlog(long id, String administrator) {

        PredlogKategorije predlog = pronadjiNoviPredlog(id);

        predlog.setStatus(StatusPredloga.ODBIJEN);
        predlog.setReseniNaziv(null);

        String message = "Your suggestion for the category “" + predlog.getPredlozeniNaziv() + "” has been rejected.";

        notifikacijaService.kreirajNotifikaciju(administrator, predlog.getPodnosilac(), "Category suggestion rejected", message);

        return toDTO(predlogRepository.save(predlog));
    }

    @Transactional
    public PredlogKategorijeDTO predloziAlternativu(long id, long kategorijaId, String administrator) {

        PredlogKategorije predlog = pronadjiNoviPredlog(id);

        KategorijaNamirnice kategorija = kategorijaRepository.findById(kategorijaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The selected category does not exist."));

        predlog.setStatus(StatusPredloga.REGULISAN);
        predlog.setReseniNaziv(kategorija.getNazivKategorije());

        String message = "Instead of “" + predlog.getPredlozeniNaziv() + "”, the administrator suggested the category “" + kategorija.getNazivKategorije() + "”.";

        notifikacijaService.kreirajNotifikaciju(administrator, predlog.getPodnosilac(), "Alternative category suggestion", message);

        return toDTO(predlogRepository.save(predlog));
    }

    private Namirnica findIngredient(Long id) {

        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an ingredient.");
        }

        return ingredientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found."));
    }

    private PredlogKategorije pronadjiNoviPredlog(long id) {

        PredlogKategorije predlog = predlogRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category suggestion not found."));

        if (predlog.getStatus() != StatusPredloga.NOV) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This suggestion has already been processed.");
        }

        return predlog;
    }

    private String proveriNaziv(String naziv) {

        if (naziv == null || naziv.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category name is required.");
        }

        naziv = naziv.strip();

        if (naziv.codePointCount(0, naziv.length()) > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category name cannot exceed 100 characters.");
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