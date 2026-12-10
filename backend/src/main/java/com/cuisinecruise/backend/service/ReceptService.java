package com.cuisinecruise.backend.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.cuisinecruise.backend.dto.ReceptPretragaDTO;
import com.cuisinecruise.backend.dto.OcenaStatistikaDTO;
import com.cuisinecruise.backend.repository.OcenaReceptaRepository;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.model.Recept;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.ReceptRepository;

@Service
public class ReceptService {

    private final ReceptRepository receptRepository;
    private final KorisnikRepository korisnikRepository;
    private final OcenaReceptaRepository ocenaRepository;

    public ReceptService(
            ReceptRepository receptRepository,
            KorisnikRepository korisnikRepository,
            OcenaReceptaRepository ocenaRepository) {

        this.receptRepository = receptRepository;
        this.korisnikRepository = korisnikRepository;
        this.ocenaRepository = ocenaRepository;
    }

    public List<Recept> getAll() {
        return receptRepository.findAll();
    }

    public Optional<Recept> getById(Long id) {
        return receptRepository.findById(id);
    }

    public Page<ReceptPretragaDTO> searchRecipes(
            String query,
            Pageable pageable) {

        Page<Recept> recepti;

        if (query == null || query.isBlank()) {
            recepti = receptRepository.findAll(pageable);
        } else {
            recepti = receptRepository
                    .findByNazivContainingIgnoreCase(
                            query.trim(),
                            pageable
                    );
        }

        Set<String> autorIds = recepti.getContent()
                .stream()
                .map(Recept::getAutorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, String> autori = korisnikRepository
                .findAllById(autorIds)
                .stream()
                .collect(Collectors.toMap(
                        Korisnik::getId,
                        Korisnik::getKorisnickoIme
                ));

        // Jedan grupni upit za ocene svih recepata na ovoj stranici.
        Set<Long> receptIds = recepti.getContent().stream()
                .map(Recept::getId)
                .collect(Collectors.toSet());
        Map<Long, OcenaStatistikaDTO> statistike = receptIds.isEmpty()
                ? Map.of()
                : ocenaRepository.findStatistike(receptIds).stream()
                    .collect(Collectors.toMap(OcenaStatistikaDTO::receptId, s -> s));

        return recepti.map(recept -> new ReceptPretragaDTO(
                recept.getId(),
                recept.getNaziv(),
                recept.getBrojPorcija(),
                recept.getTrajanjePripremeMinuti(),
                recept.getRegionAutora(),
                recept.getImageUrl(),
                autori.getOrDefault(
                        recept.getAutorId(),
                        "Unknown author"
                ),
                statistike.containsKey(recept.getId())
                        ? Math.round(statistike.get(recept.getId()).prosecnaOcena() * 100.0) / 100.0
                        : 0,
                statistike.containsKey(recept.getId())
                        ? statistike.get(recept.getId()).brojOcena()
                        : 0
        ));
    }
}