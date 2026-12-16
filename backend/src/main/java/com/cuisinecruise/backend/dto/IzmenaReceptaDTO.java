
package com.cuisinecruise.backend.dto;

public record IzmenaReceptaDTO(
        String naziv,
        String opis,
        Integer brojPorcija,
        Integer trajanjePripremeMinuti,
        String regionAutora
) {
}
