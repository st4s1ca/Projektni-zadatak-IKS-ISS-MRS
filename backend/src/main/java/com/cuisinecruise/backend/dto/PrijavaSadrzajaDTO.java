package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.PrijavaSadrzaja;
import com.cuisinecruise.backend.model.StatusPrijave;
import com.cuisinecruise.backend.model.TipPrijavljenogSadrzaja;
import java.time.OffsetDateTime;

public record PrijavaSadrzajaDTO(
        Long id, TipPrijavljenogSadrzaja tipSadrzaja, Long sadrzajId,
        String razlog, String podnosilacId, OffsetDateTime datumPodnosenja,
        StatusPrijave status, String razlogOdbijanja, OffsetDateTime datumObrade
) {
    public static PrijavaSadrzajaDTO from(PrijavaSadrzaja prijava) {
        return new PrijavaSadrzajaDTO(prijava.getId(), prijava.getTipSadrzaja(),
                prijava.getSadrzajId(), prijava.getRazlog(), prijava.getPodnosilacId(),
                prijava.getDatumPodnosenja(), prijava.getStatus(),
                prijava.getRazlogOdbijanja(), prijava.getDatumObrade());
    }
}
