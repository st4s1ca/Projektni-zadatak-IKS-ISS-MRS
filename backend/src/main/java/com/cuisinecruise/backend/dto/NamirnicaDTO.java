package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.JedinicaMere;
import com.cuisinecruise.backend.model.TipNamirnice;

import java.util.List;

public record NamirnicaDTO(
        Long id,
        String naziv,
        Long kategorijaId,
        String nazivKategorije,
        JedinicaMere jedinicaMere,
        List<JedinicaMere> dozvoljeneJedinice,
        TipNamirnice tip,
        boolean kolicinaOpciona,
        List<AlergenDTO> alergeni
) {
}
