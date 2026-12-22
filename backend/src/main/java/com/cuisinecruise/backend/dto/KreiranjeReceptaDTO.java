
package com.cuisinecruise.backend.dto;

import java.util.List;

public record KreiranjeReceptaDTO(
        String naziv,
        String opis,
        Integer brojPorcija,
        Integer trajanjePripremeMinuti,
        String regionAutora,
        Long tipJelaId,
        Long tipObrokaId,
        Long tipIshraneId,
        List<SastojakZahtevDTO> sastojci
) {
}
