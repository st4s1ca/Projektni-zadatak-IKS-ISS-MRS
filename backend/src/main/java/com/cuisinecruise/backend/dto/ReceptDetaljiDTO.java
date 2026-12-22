package com.cuisinecruise.backend.dto;

import java.util.List;

public record ReceptDetaljiDTO(
        Long id,
        String naziv,
        String opis,
        Integer brojPorcija,
        Integer trajanjePripremeMinuti,
        String regionAutora,
        String autorId,
        String imageUrl,
        Long tipJelaId,
        Long tipObrokaId,
        Long tipIshraneId,
        List<SastojakReceptaDTO> sastojci,
        List<AlergenDTO> alergeni
) {
}
