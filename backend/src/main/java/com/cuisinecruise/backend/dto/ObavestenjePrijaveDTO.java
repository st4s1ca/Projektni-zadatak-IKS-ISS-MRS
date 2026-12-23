package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.ObavestenjePrijave;
import com.cuisinecruise.backend.model.StatusPrijave;
import java.time.OffsetDateTime;

public record ObavestenjePrijaveDTO(Long id, Long prijavaId, StatusPrijave status,
                                     String poruka, OffsetDateTime datumKreiranja) {
    public static ObavestenjePrijaveDTO from(ObavestenjePrijave o) {
        return new ObavestenjePrijaveDTO(o.getId(), o.getPrijavaId(),
                o.getStatus(), o.getPoruka(), o.getDatumKreiranja());
    }
}
