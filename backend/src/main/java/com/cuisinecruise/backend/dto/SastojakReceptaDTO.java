package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.JedinicaMere;
import com.cuisinecruise.backend.model.TipNamirnice;

import java.math.BigDecimal;

public record SastojakReceptaDTO(
        Long namirnicaId,
        String naziv,
        TipNamirnice tip,
        BigDecimal kolicina,
        JedinicaMere jedinica,
        boolean kolicinaOpciona
) {
}
