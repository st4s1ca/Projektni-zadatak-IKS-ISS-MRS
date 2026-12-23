package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.JedinicaMere;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record SastojakZahtevDTO(
        Long namirnicaId,
        BigDecimal kolicina,
        JedinicaMere jedinica
) {
    // Ne dozvoli skraćivanje decimalnog ID-a ili izbor jedinice rednim brojem.
    @JsonCreator
    public static SastojakZahtevDTO izZahteva(
            @JsonProperty("namirnicaId") BigDecimal id,
            @JsonProperty("kolicina") BigDecimal kolicina,
            @JsonProperty("jedinica") String jedinica) {
        return new SastojakZahtevDTO(
                id == null ? null : id.longValueExact(),
                kolicina,
                jedinica == null ? null : JedinicaMere.valueOf(jedinica)
        );
    }
}
