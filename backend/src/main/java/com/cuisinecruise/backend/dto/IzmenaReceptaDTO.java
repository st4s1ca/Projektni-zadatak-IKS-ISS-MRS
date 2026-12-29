
package com.cuisinecruise.backend.dto;

import java.util.List;

public record IzmenaReceptaDTO(
        String naziv,
        String opis,
        Integer brojPorcija,
        Integer trajanjePripremeMinuti,
        String regionAutora,
        Long tipJelaId,
        Long tipObrokaId,
        Long tipIshraneId,
        List<SastojakZahtevDTO> sastojci,
        KreiranjeReceptaDTO.DodatniPodaci dodaci
) {
}
