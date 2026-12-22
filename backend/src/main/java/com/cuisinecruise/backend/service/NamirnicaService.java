package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.AlergenDTO;
import com.cuisinecruise.backend.dto.NamirnicaDTO;
import com.cuisinecruise.backend.model.Alergen;
import com.cuisinecruise.backend.model.Namirnica;
import com.cuisinecruise.backend.repository.NamirnicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
public class NamirnicaService {

    private final NamirnicaRepository namirnicaRepository;

    public NamirnicaService(NamirnicaRepository namirnicaRepository) {
        this.namirnicaRepository = namirnicaRepository;
    }

    @Transactional(readOnly = true)
    public List<NamirnicaDTO> pretrazi(String query) {
        return namirnicaRepository.findByNazivContainingIgnoreCaseOrderByNazivAsc(query)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private NamirnicaDTO toDTO(Namirnica n) {
        return new NamirnicaDTO(
                n.getId(), n.getNaziv(),
                n.getKategorija().getKategorijaId(),
                n.getKategorija().getNazivKategorije(),
                n.getJedinicaMere(), n.getJedinicaMere().dozvoljeneJedinice(),
                n.getTip(), n.isKolicinaOpciona(), alergeni(n.getAlergeni().stream())
        );
    }

    static List<AlergenDTO> alergeni(Stream<Alergen> alergeni) {
        return alergeni.map(a -> new AlergenDTO(a.getAlergenId(), a.getNazivAlergena()))
                .distinct()
                .sorted(Comparator.comparing(AlergenDTO::name))
                .toList();
    }
}
