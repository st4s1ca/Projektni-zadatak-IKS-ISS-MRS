
package com.cuisinecruise.backend.dto;

public record KreiranjeReceptaDTO(
        String naziv,
        String opis,
        Integer brojPorcija,
        Integer trajanjePripremeMinuti,
        String regionAutora,
        Long tipJelaId,
        Long tipObrokaId,
        Long tipIshraneId
) {
}
