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
        List<String> fotografije,
        String videoUrl,
        String videoLink,
        String drzava,
        String regionPorekla,
        String grad,
        Double sirina,
        Double duzina,
        String prica,
        Long tipJelaId,
        Long tipObrokaId,
        Long tipIshraneId,
        List<SastojakReceptaDTO> sastojci,
        List<AlergenDTO> alergeni
) {
}
