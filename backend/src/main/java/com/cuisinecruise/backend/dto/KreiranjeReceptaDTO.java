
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
        List<SastojakZahtevDTO> sastojci,
        DodatniPodaci dodaci
) {
    public record DodatniPodaci(
            String drzava, String regionPorekla, String grad,
            Double sirina, Double duzina, String prica,
            boolean ukloniGlavnu, List<String> fotografije,
            boolean ukloniVideo, String videoLink
    ) {}
}
