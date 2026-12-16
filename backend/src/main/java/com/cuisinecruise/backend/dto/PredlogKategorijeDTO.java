package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.PredlogKategorije.StatusPredloga;

import java.time.LocalDate;

public record PredlogKategorijeDTO(
        String id,
        String element,
        String proposedName,
        String explanation,
        StatusPredloga status,
        String submittedBy,
        LocalDate submittedAt,
        String resolvedCategoryName
) {
}