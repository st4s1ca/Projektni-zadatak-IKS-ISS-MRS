
package com.cuisinecruise.backend.dto;

import java.util.List;

public record IzmenaReceptaDTO(
        String naziv,
        String opis,
        Integer brojPorcija,
        Integer trajanjePripremeMinuti,
        String regionAutora,
        List<SastojakZahtevDTO> sastojci
) {
}
